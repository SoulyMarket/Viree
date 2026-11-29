package com.ridecrew.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridecrew.app.AppContainer
import com.ridecrew.app.data.model.MemberStatus
import com.ridecrew.app.data.model.Ride
import com.ridecrew.app.data.model.RideStatus
import com.ridecrew.app.util.friendlyMessage
import com.ridecrew.app.util.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUi(
    val loading: Boolean = true,
    val error: String? = null,
    val myUid: String = "",
    /** A ride that is running right now and that I am part of. */
    val activeRide: Ride? = null,
    val nextRide: Ride? = null,
    val invitations: List<Ride> = emptyList(),
    val upcoming: List<Ride> = emptyList(),
    val message: String? = null,
)

/** Statuses that count as "in" for the party headcount. */
val IN_STATUSES = setOf(MemberStatus.ACCEPTED, MemberStatus.CONFIRMED, MemberStatus.RIDING)

class HomeViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(HomeUi())
    val ui: StateFlow<HomeUi> = _ui.asStateFlow()

    init { observe() }

    fun retry() {
        _ui.update { it.copy(loading = true, error = null) }
        observe()
    }

    private var observing = false

    private fun observe() {
        if (observing) return
        observing = true
        viewModelScope.launch {
            combine(c.rides.observeMyRides(), c.users.observeMe()) { rides, me -> rides to me }
                .catch { e ->
                    observing = false
                    _ui.update { it.copy(loading = false, error = e.friendlyMessage()) }
                }
                .collect { (rides, me) ->
                    val uid = c.auth.currentUid.orEmpty()
                    val blocked = me?.blocked.orEmpty()
                    val now = System.currentTimeMillis()
                    val live = rides.filter { it.status == RideStatus.SCHEDULED || it.status == RideStatus.ACTIVE }
                    val invitations = live.filter { it.statusOf(uid) == MemberStatus.INVITED && it.leaderId !in blocked }
                    val mine = live.filter {
                        it.statusOf(uid) in setOf(MemberStatus.ACCEPTED, MemberStatus.CONFIRMED, MemberStatus.RIDING, MemberStatus.MISSED) &&
                            // A scheduled ride that never started disappears a few hours after its start time.
                            (it.status == RideStatus.ACTIVE || it.startMillis > now - 6 * 3600_000L)
                    }.sortedBy { it.startMillis }
                    val active = mine.firstOrNull { it.status == RideStatus.ACTIVE && it.statusOf(uid) == MemberStatus.RIDING }
                    val scheduled = mine.filter { it != active }
                    _ui.update {
                        it.copy(
                            loading = false, error = null, myUid = uid,
                            activeRide = active,
                            nextRide = scheduled.firstOrNull(),
                            upcoming = scheduled.drop(1),
                            invitations = invitations,
                        )
                    }
                }
        }
    }

    fun respond(ride: Ride, accept: Boolean) {
        viewModelScope.launch {
            runCatchingCancellable {
                val name = c.users.getMe()?.name.orEmpty()
                c.rides.respond(ride, accept, name)
            }
                .onSuccess { _ui.update { it.copy(message = if (accept) "You're in for ${ride.title}." else "Invitation declined.", error = null) } }
                .onFailure { e -> _ui.update { it.copy(error = e.friendlyMessage(), message = null) } }
        }
    }

    fun clearMessage() = _ui.update { it.copy(message = null, error = null) }
}
