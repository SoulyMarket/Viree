package com.ridecrew.app.ui.screens.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridecrew.app.AppContainer
import com.ridecrew.app.data.model.EmergencyContact
import com.ridecrew.app.data.model.Medical
import com.ridecrew.app.util.PhoneUtils
import com.ridecrew.app.util.friendlyMessage
import com.ridecrew.app.util.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactsUi(
    val loaded: Boolean = false,
    val contacts: List<EmergencyContact> = emptyList(),
    val bloodType: String = "",
    val notes: String = "",
    val smsFallback: Boolean = true,
    val saving: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val myName: String = "",
)

class ContactsViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(ContactsUi())
    val ui: StateFlow<ContactsUi> = _ui.asStateFlow()

    companion object {
        const val MAX_CONTACTS = 5
    }

    init {
        viewModelScope.launch {
            val me = runCatchingCancellable { c.users.observeMe().first { it != null } }.getOrNull()
            val sms = c.settings.current().smsFallback
            _ui.update {
                it.copy(
                    loaded = true,
                    contacts = me?.emergencyContacts.orEmpty(),
                    bloodType = me?.medical?.bloodType.orEmpty(),
                    notes = me?.medical?.notes.orEmpty(),
                    smsFallback = sms,
                    myName = me?.name.orEmpty(),
                    error = if (me == null) "Couldn't load your profile. Check your connection." else null,
                )
            }
        }
    }

    /** Adds a contact. Returns an error message, or null when it worked. */
    fun addContact(name: String, phone: String): String? {
        val normalized = PhoneUtils.normalize(phone)
        val cleanName = name.trim()
        val state = _ui.value
        val error = when {
            cleanName.isEmpty() -> "Enter the contact's name."
            !PhoneUtils.isValid(normalized) -> "Enter a valid phone number, for example +212 6 12 34 56 78."
            state.contacts.size >= MAX_CONTACTS -> "You can add up to $MAX_CONTACTS contacts."
            state.contacts.any { it.phone == normalized } -> "That number is already in your list."
            else -> null
        }
        if (error != null) return error
        _ui.update {
            val first = it.contacts.isEmpty()
            it.copy(contacts = it.contacts + EmergencyContact(cleanName, normalized, primary = first), message = null)
        }
        return null
    }

    fun remove(index: Int) = _ui.update { state ->
        val list = state.contacts.toMutableList().also { if (index in it.indices) it.removeAt(index) }
        // Keep exactly one primary contact.
        val fixed = if (list.isNotEmpty() && list.none { it.primary }) list.mapIndexed { i, c -> c.copy(primary = i == 0) } else list
        state.copy(contacts = fixed)
    }

    fun makePrimary(index: Int) = _ui.update { state ->
        state.copy(contacts = state.contacts.mapIndexed { i, c -> c.copy(primary = i == index) })
    }

    fun setBloodType(v: String) = _ui.update { it.copy(bloodType = v) }
    fun setNotes(v: String) = _ui.update { it.copy(notes = v) }

    fun setSmsFallback(v: Boolean) {
        _ui.update { it.copy(smsFallback = v) }
        viewModelScope.launch { c.settings.setSmsFallback(v) }
    }

    fun clearMessage() = _ui.update { it.copy(message = null, error = null) }

    fun save(onDone: () -> Unit) {
        val state = _ui.value
        if (state.contacts.isEmpty()) {
            _ui.update { it.copy(error = "Add at least one emergency contact. They are who we text if you crash.") }
            return
        }
        _ui.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            runCatchingCancellable { c.users.saveEmergency(state.contacts, Medical(state.bloodType, state.notes)) }
                .onSuccess { _ui.update { it.copy(saving = false) }; onDone() }
                .onFailure { e -> _ui.update { it.copy(saving = false, error = e.friendlyMessage()) } }
        }
    }

    /** Texts every contact. Call only when the SMS permission is granted. */
    fun sendTestAlert() {
        val state = _ui.value
        if (state.contacts.isEmpty()) {
            _ui.update { it.copy(error = "Add a contact first.") }
            return
        }
        val text = "RideCrew test: ${state.myName.ifBlank { "A rider" }} added you as an emergency contact."
        val sent = c.sms.sendAll(state.contacts.map { it.phone }, text)
        _ui.update {
            if (sent == state.contacts.size) it.copy(message = "Test alert sent to $sent ${if (sent == 1) "contact" else "contacts"}.", error = null)
            else it.copy(error = "Only $sent of ${state.contacts.size} test messages could be sent. Check your SIM and signal.", message = null)
        }
    }

    fun showError(text: String) = _ui.update { it.copy(error = text, message = null) }
}
