package com.ridecrew.app.ui.screens.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridecrew.app.AppContainer
import com.ridecrew.app.data.model.FriendRequest
import com.ridecrew.app.data.model.PublicProfile
import com.ridecrew.app.data.model.RequestStatus
import com.ridecrew.app.util.friendlyMessage
import com.ridecrew.app.util.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FriendsUi(
    val query: String = "",
    val searching: Boolean = false,
    /** Null until the first search; then the (possibly empty) list of matches. */
    val results: List<PublicProfile>? = null,
    val friends: List<PublicProfile> = emptyList(),
    val incoming: List<FriendRequest> = emptyList(),
    val sentTo: Set<String> = emptySet(),
    val blocked: List<PublicProfile> = emptyList(),
    val loadedFriends: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class FriendsViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(FriendsUi())
    val ui: StateFlow<FriendsUi> = _ui.asStateFlow()

    init {
        viewModelScope.launch { c.friends.observeFriends().collect { f -> _ui.update { it.copy(friends = f, loadedFriends = true) } } }
        viewModelScope.launch { c.friends.observeIncoming().collect { r -> _ui.update { it.copy(incoming = r) } } }
        viewModelScope.launch {
            c.friends.observeOutgoing().collect { out ->
                _ui.update { it.copy(sentTo = out.filter { r -> r.status == RequestStatus.PENDING }.map { r -> r.to }.toSet()) }
            }
        }
        viewModelScope.launch { c.friends.observeBlocked().collect { b -> _ui.update { it.copy(blocked = b) } } }
    }

    fun setQuery(q: String) = _ui.update { it.copy(query = q, error = null) }
    fun clearMessage() = _ui.update { it.copy(message = null, error = null) }

    fun search() {
        val q = _ui.value.query
        if (q.isBlank()) return
        _ui.update { it.copy(searching = true, error = null, message = null) }
        viewModelScope.launch {
            runCatchingCancellable { c.friends.search(q) }
                .onSuccess { r -> _ui.update { it.copy(searching = false, results = r) } }
                .onFailure { e -> _ui.update { it.copy(searching = false, error = e.friendlyMessage()) } }
        }
    }

    fun sendRequest(target: PublicProfile) {
        viewModelScope.launch {
            runCatchingCancellable {
                val me = c.users.getMe()
                c.friends.sendRequest(target, me?.name.orEmpty(), me?.username.orEmpty())
            }
                .onSuccess { _ui.update { it.copy(message = "Request sent to ${target.name}.", error = null) } }
                .onFailure { e -> _ui.update { it.copy(error = e.friendlyMessage(), message = null) } }
        }
    }

    fun accept(r: FriendRequest) = act("You and ${r.fromName.ifBlank { "this rider" }} are now friends.") { c.friends.accept(r) }
    fun decline(r: FriendRequest) = act("Request declined.") { c.friends.decline(r) }
    fun block(p: PublicProfile) = act("${p.name} is blocked. They can't invite you or find you.") { c.users.block(p.id) }
    fun unblock(p: PublicProfile) = act("${p.name} is unblocked.") { c.users.unblock(p.id) }
    fun report(p: PublicProfile, reason: String) = act("Thanks. Your report about ${p.name} was sent.") { c.users.report(p.id, reason) }

    private fun act(success: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatchingCancellable { block() }
                .onSuccess { _ui.update { it.copy(message = success, error = null) } }
                .onFailure { e -> _ui.update { it.copy(error = e.friendlyMessage(), message = null) } }
        }
    }
}
