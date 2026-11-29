package com.ridecrew.app

import android.content.Context
import com.ridecrew.app.data.model.MemberStatus
import com.ridecrew.app.util.Notif
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Background work that runs for as long as someone is signed in and the app process is alive:
 * syncing friend requests, notifying about new invitations, and keeping ride alarms in step with Firestore.
 * Everything is cancelled automatically on sign out.
 *
 * Invitation notifications are local: they only appear while the app process is alive. Real push
 * (FCM through Cloud Functions) is on the cut list.
 */
class SessionManager(private val c: AppContainer, private val scope: CoroutineScope) {
    private var job: Job? = null
    private val prefs by lazy { c.app.getSharedPreferences("session", Context.MODE_PRIVATE) }

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            c.auth.authState.collectLatest { uid ->
                if (uid != null) runSession(uid)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private suspend fun runSession(uid: String) = coroutineScope {
        // The sender of a friend request adds the new friend to their own list once it is accepted.
        launch {
            combine(c.friends.observeOutgoing(), c.users.observeMe()) { out, me -> out to me }
                .collect { (out, me) ->
                    if (me != null) runCatching { c.friends.syncAcceptedOutgoing(out, me.friends, me.blocked) }
                }
        }

        // Notify once per new invitation. Invitations from riders I blocked are ignored.
        launch {
            combine(c.rides.observeMyRides(), c.users.observeMe()) { rides, me -> rides to me }
                .catch { }
                .collect { (rides, me) ->
                    val blocked = me?.blocked.orEmpty()
                    val seen = prefs.getStringSet(KEY_SEEN_INVITES, emptySet()).orEmpty().toMutableSet()
                    var changed = false
                    rides.filter { it.statusOf(uid) == MemberStatus.INVITED && it.leaderId !in blocked }.forEach { ride ->
                        if (seen.add(ride.id)) {
                            changed = true
                            Notif.notifyInvite(c.app, ride, ride.members[ride.leaderId]?.name ?: "A friend")
                        }
                    }
                    if (changed) prefs.edit().putStringSet(KEY_SEEN_INVITES, seen).apply()
                }
        }
    }

    private companion object {
        const val KEY_SEEN_INVITES = "seen_invites"
    }
}
