package com.ridecrew.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridecrew.app.AppContainer
import com.ridecrew.app.util.friendlyMessage
import com.ridecrew.app.util.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUi(
    val loaded: Boolean = false,
    val name: String = "",
    val username: String = "",
    val city: String = "",
    val bike: String = "",
    val fuelRange: String = "",
    val saving: Boolean = false,
    val savedMessage: String? = null,
    val error: String? = null,
)

class ProfileViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(ProfileUi())
    val ui: StateFlow<ProfileUi> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            val me = runCatchingCancellable { c.users.observeMe().first { it != null } }.getOrNull()
            _ui.update {
                it.copy(
                    loaded = true,
                    name = me?.name.orEmpty(),
                    username = me?.username.orEmpty(),
                    city = me?.city.orEmpty(),
                    bike = me?.bike.orEmpty(),
                    fuelRange = me?.fuelRangeKm?.takeIf { km -> km > 0 }?.toString().orEmpty(),
                    error = if (me == null) "Couldn't load your profile. Check your connection." else null,
                )
            }
        }
    }

    fun setName(v: String) = _ui.update { it.copy(name = v, savedMessage = null) }
    fun setCity(v: String) = _ui.update { it.copy(city = v, savedMessage = null) }
    fun setBike(v: String) = _ui.update { it.copy(bike = v, savedMessage = null) }
    fun setFuelRange(v: String) = _ui.update { it.copy(fuelRange = v.filter { ch -> ch.isDigit() }.take(4), savedMessage = null) }

    fun save(onDone: (() -> Unit)? = null) {
        val s = _ui.value
        if (s.name.isBlank()) {
            _ui.update { it.copy(error = "Your name can't be empty.") }
            return
        }
        _ui.update { it.copy(saving = true, error = null, savedMessage = null) }
        viewModelScope.launch {
            runCatchingCancellable { c.users.updateProfile(s.name, s.city, s.bike, s.fuelRange.toIntOrNull() ?: 0) }
                .onSuccess {
                    _ui.update { it.copy(saving = false, savedMessage = "Profile saved.") }
                    onDone?.invoke()
                }
                .onFailure { e -> _ui.update { it.copy(saving = false, error = e.friendlyMessage()) } }
        }
    }

    fun logout() {
        c.auth.signOut()
    }
}
