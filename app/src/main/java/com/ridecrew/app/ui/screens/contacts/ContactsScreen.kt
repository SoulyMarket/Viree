package com.ridecrew.app.ui.screens.contacts

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecrew.app.appViewModel
import com.ridecrew.app.ui.components.BackBar
import com.ridecrew.app.ui.components.Caption
import com.ridecrew.app.ui.components.LoadingBox
import com.ridecrew.app.ui.components.NoticeBanner
import com.ridecrew.app.ui.components.OutlineButton
import com.ridecrew.app.ui.components.PrimaryButton
import com.ridecrew.app.ui.components.RcCard
import com.ridecrew.app.ui.components.RcTextField
import com.ridecrew.app.ui.components.RcToggle
import com.ridecrew.app.ui.components.ScreenBackground
import com.ridecrew.app.ui.components.ScreenTitle
import com.ridecrew.app.ui.components.SectionHeading
import com.ridecrew.app.ui.components.SettingRow
import com.ridecrew.app.ui.components.TextLink
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType
import com.ridecrew.app.util.PickPhoneContact
import com.ridecrew.app.util.openAppSettings
import com.ridecrew.app.util.readPickedContact

@Composable
fun ContactsScreen(onboarding: Boolean, onBack: () -> Unit, onDone: () -> Unit) {
    val vm = appViewModel { ContactsViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var newName by rememberSaveable { mutableStateOf("") }
    var newPhone by rememberSaveable { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var smsDenied by remember { mutableStateOf(false) }

    fun addFromForm() {
        val error = vm.addContact(newName, newPhone)
        formError = error
        if (error == null) { newName = ""; newPhone = "" }
    }

    val pickContact = rememberLauncherForActivityResult(PickPhoneContact()) { uri ->
        if (uri != null) {
            val picked = readPickedContact(context, uri)
            if (picked == null) {
                vm.showError("Couldn't read that contact. Type the number in instead.")
            } else {
                val error = vm.addContact(picked.name, picked.phone)
                if (error != null) vm.showError(error)
            }
        }
    }

    val smsPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        smsDenied = !granted
        if (granted) vm.sendTestAlert()
    }

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!onboarding) BackBar(onBack) else Spacer(Modifier.height(24.dp))
                ScreenTitle("Emergency contacts")
                Caption("If we detect a crash and you don't answer, these people get a text with your location. Add 1 to 5 contacts.")

                if (!ui.loaded) LoadingBox()

                ui.message?.let { NoticeBanner(it, icon = "check_circle") }
                ui.error?.let { NoticeBanner(it, icon = "error") }
                if (smsDenied) {
                    NoticeBanner("SMS permission is off, so texts can't be sent. Turn it on in Settings.", icon = "sms_failed")
                    TextLink("Fix in Settings", { openAppSettings(context) })
                }

                if (ui.loaded && ui.contacts.isEmpty()) {
                    RcCard {
                        Text("No contacts yet", style = RcType.Body15Semi, color = Rc.TextPrimary)
                        Caption("Add someone who should hear from you first if something goes wrong.")
                    }
                }

                ui.contacts.forEachIndexed { index, contact ->
                    RcCard(shape = RcShapes.CardSmall) {
                        Text(
                            if (contact.primary) "${contact.name} · Primary" else contact.name,
                            style = RcType.Body15Semi, color = Rc.TextPrimary,
                        )
                        Caption(contact.phone)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!contact.primary) TextLink("Make primary", { vm.makePrimary(index) })
                            TextLink("Remove", { vm.remove(index) }, color = Rc.TextSecondary)
                        }
                    }
                }

                if (ui.contacts.size < ContactsViewModel.MAX_CONTACTS) {
                    RcCard(shape = RcShapes.CardSmall) {
                        Text("Add a contact", style = RcType.Body15Semi, color = Rc.TextPrimary)
                        RcTextField("Name", newName, { newName = it }, placeholder = "For example, Mother")
                        RcTextField(
                            "Phone number", newPhone, { newPhone = it }, placeholder = "+212 6 12 34 56 78",
                            keyboardType = KeyboardType.Phone, errorText = formError,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlineButton("Add", { addFromForm() }, Modifier.weight(1f), icon = "add")
                            OutlineButton("Add from phone", { pickContact.launch(null) }, Modifier.weight(1f), icon = "contacts")
                        }
                    }
                }

                OutlineButton(
                    "Send test alert",
                    {
                        if (hasSmsPermission(context)) vm.sendTestAlert() else smsPermission.launch(Manifest.permission.SEND_SMS)
                    },
                    Modifier.fillMaxWidth(),
                    enabled = ui.contacts.isNotEmpty(),
                    icon = "send",
                )

                SettingRow("SMS fallback", "Send a text if mobile data drops") {
                    RcToggle(ui.smsFallback, vm::setSmsFallback, "SMS fallback")
                }

                SectionHeading("Medical info (optional)")
                Caption("Only included in crash alerts if \"Medical info in alerts\" is on in Privacy and maps.")
                RcTextField("Blood type", ui.bloodType, vm::setBloodType, placeholder = "Add blood type")
                RcTextField(
                    "Allergies or notes", ui.notes, vm::setNotes, placeholder = "Shown only in an emergency",
                    singleLine = false, minLines = 2,
                )
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                PrimaryButton(
                    if (onboarding) "Save and continue" else "Save",
                    { vm.save(onDone) },
                    loading = ui.saving,
                )
            }
        }
    }
}

private fun hasSmsPermission(context: android.content.Context): Boolean =
    androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
        android.content.pm.PackageManager.PERMISSION_GRANTED
