package com.ridecrew.app.ui.screens.profile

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
import androidx.compose.ui.Modifier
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
import com.ridecrew.app.ui.components.RcTextField
import com.ridecrew.app.ui.components.ScreenBackground
import com.ridecrew.app.ui.components.ScreenTitle
import com.ridecrew.app.ui.components.SectionHeading
import com.ridecrew.app.ui.theme.Rc

/**
 * Rider profile. Used as the Profile tab and, right after sign up, as the second onboarding step
 * (then it shows "Save and continue" and no links).
 */
@Composable
fun ProfileScreen(
    onboarding: Boolean,
    onOpenContacts: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
    onDone: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val vm = appViewModel { ProfileViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onBack != null) BackBar(onBack) else Spacer(Modifier.height(if (onboarding) 24.dp else 20.dp))
                ScreenTitle("Rider profile")
                if (ui.username.isNotEmpty()) Caption("@${ui.username}")
                if (!ui.loaded) LoadingBox()
                ui.error?.let { NoticeBanner(it, icon = "error") }
                ui.savedMessage?.let { NoticeBanner(it, icon = "check_circle") }

                RcTextField("Name", ui.name, vm::setName, placeholder = "Your name")
                RcTextField("City", ui.city, vm::setCity, placeholder = "Where you ride from")
                RcTextField("Motorcycle", ui.bike, vm::setBike, placeholder = "Make and model")
                RcTextField(
                    "Fuel range (km)", ui.fuelRange, vm::setFuelRange, placeholder = "Distance on a full tank",
                    keyboardType = KeyboardType.Number,
                )
                Caption("We warn you when a route is longer than 80% of your fuel range.")

                if (!onboarding) {
                    SectionHeading("Account")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlineButton("Emergency contacts", onOpenContacts, Modifier.weight(1f), icon = "emergency")
                        OutlineButton("Friends", onOpenFriends, Modifier.weight(1f), icon = "group")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlineButton("Ride history", onOpenHistory, Modifier.weight(1f), icon = "history")
                        OutlineButton("Privacy and maps", onOpenSettings, Modifier.weight(1f), icon = "shield")
                    }
                    OutlineButton("Permissions", onOpenPermissions, Modifier.fillMaxWidth(), icon = "verified_user")
                    OutlineButton("Log out", { vm.logout() }, Modifier.fillMaxWidth(), icon = "logout", contentColor = Rc.Accent)
                }
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                PrimaryButton(
                    if (onboarding) "Save and continue" else "Save profile",
                    { vm.save(if (onboarding) onDone else null) },
                    loading = ui.saving,
                )
            }
        }
    }
}


