package com.ridecrew.app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Background work that runs for as long as someone is signed in and the app process is alive:
 * friend-request syncing now, and later invitation notifications and alarm syncing.
 * Everything is cancelled automatically on sign out.
 */
class SessionManager(private val c: AppContainer, private val scope: CoroutineScope) {
    private var job: Job? = null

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
    }
}
