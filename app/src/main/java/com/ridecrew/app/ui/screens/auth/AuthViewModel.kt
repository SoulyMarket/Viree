package com.ridecrew.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridecrew.app.AppContainer
import com.ridecrew.app.util.PhoneUtils
import com.ridecrew.app.util.UsernameRules
import com.ridecrew.app.util.friendlyMessage
import com.ridecrew.app.util.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUi(val loading: Boolean = false, val error: String? = null)

class AuthViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(AuthUi())
    val ui: StateFlow<AuthUi> = _ui.asStateFlow()

    fun signIn(email: String, password: String, onDone: () -> Unit) {
        if (_ui.value.loading) return
        if (!email.contains("@")) return fail("Enter the email you signed up with.")
        if (password.isEmpty()) return fail("Enter your password.")
        run(onDone) { c.auth.signIn(email, password) }
    }

    fun signUp(name: String, username: String, phone: String, email: String, password: String, onDone: () -> Unit) {
        if (_ui.value.loading) return
        if (name.isBlank()) return fail("Enter your name.")
        if (!UsernameRules.isValid(UsernameRules.normalize(username))) {
            return fail("Username must be 3 to 20 characters: letters, numbers or underscore.")
        }
        if (!PhoneUtils.isValid(PhoneUtils.normalize(phone))) return fail("Enter a valid phone number, for example +212 6 12 34 56 78.")
        if (!email.contains("@") || !email.contains(".")) return fail("Enter a valid email address.")
        if (password.length < 8) return fail("Password needs at least 8 characters.")
        run(onDone) { c.auth.signUp(name, username, phone, email, password) }
    }

    private fun fail(message: String) = _ui.update { it.copy(error = message) }

    private fun run(onDone: () -> Unit, block: suspend () -> Unit) {
        _ui.value = AuthUi(loading = true)
        viewModelScope.launch {
            runCatchingCancellable { block() }
                .onSuccess { _ui.value = AuthUi(); onDone() }
                .onFailure { _ui.value = AuthUi(error = it.friendlyMessage()) }
        }
    }
}
