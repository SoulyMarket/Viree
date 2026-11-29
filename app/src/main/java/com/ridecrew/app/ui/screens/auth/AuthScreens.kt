package com.ridecrew.app.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecrew.app.appViewModel
import com.ridecrew.app.ui.components.Caption
import com.ridecrew.app.ui.components.NoticeBanner
import com.ridecrew.app.ui.components.PrimaryButton
import com.ridecrew.app.ui.components.RcCard
import com.ridecrew.app.ui.components.RcTextField
import com.ridecrew.app.ui.components.ScreenBackground
import com.ridecrew.app.ui.components.ScreenTitle
import com.ridecrew.app.ui.components.TextLink
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcType
import com.ridecrew.app.util.PhoneUtils

@Composable
fun LoginScreen(onLoggedIn: () -> Unit, onGoSignup: () -> Unit) {
    val vm = appViewModel { AuthViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    ScreenBackground {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Caption("RIDECREW")
            ScreenTitle("Welcome back", large = true)
            Caption("Log in to see your rides, chats and crew.")
            Spacer(Modifier.height(8.dp))
            RcTextField("Email", email, { email = it }, placeholder = "you@example.com", keyboardType = KeyboardType.Email)
            RcTextField(
                "Password", password, { password = it }, placeholder = "Your password",
                password = true, keyboardType = KeyboardType.Password, imeAction = ImeAction.Done,
                onImeAction = { vm.signIn(email, password, onLoggedIn) },
            )
            ui.error?.let { NoticeBanner(it, icon = "error") }
            Spacer(Modifier.height(4.dp))
            PrimaryButton("Log in", { vm.signIn(email, password, onLoggedIn) }, loading = ui.loading)
            Row2 { TextLink("Create an account", onGoSignup) }
        }
    }
}

@Composable
fun SignupScreen(onSignedUp: () -> Unit, onGoLogin: () -> Unit) {
    val vm = appViewModel { AuthViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("${PhoneUtils.DEFAULT_PREFIX} ") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    ScreenBackground {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Caption("RIDECREW")
            ScreenTitle("Create account")
            RcTextField("Full name", name, { name = it }, placeholder = "Your name")
            RcTextField("Username", username, { username = it }, placeholder = "Letters, numbers and _ (3 to 20)")
            RcTextField("Phone number", phone, { phone = it }, placeholder = "+212", keyboardType = KeyboardType.Phone)
            RcTextField("Email", email, { email = it }, placeholder = "you@example.com", keyboardType = KeyboardType.Email)
            RcTextField(
                "Password", password, { password = it }, placeholder = "At least 8 characters",
                password = true, keyboardType = KeyboardType.Password, imeAction = ImeAction.Done,
            )
            RcCard(shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Text("Location privacy", style = RcType.Body15Semi, color = Rc.TextPrimary)
                Text(
                    "Your location is shared only with your party during an active ride. Crash alerts also send it to your emergency contacts.",
                    style = RcType.Caption13, color = Rc.TextSecondary,
                )
            }
            ui.error?.let { NoticeBanner(it, icon = "error") }
            Spacer(Modifier.height(4.dp))
            PrimaryButton("Continue", { vm.signUp(name, username, phone, email, password, onSignedUp) }, loading = ui.loading)
            Row2 { TextLink("I already have an account", onGoLogin) }
        }
    }
}

@Composable
private fun Row2(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { content() }
}

/** Shown when google-services.json is missing, so the app explains the setup instead of crashing. */
@Composable
fun FirebaseMissingScreen() {
    ScreenBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(32.dp))
            Caption("RIDECREW")
            ScreenTitle("Firebase is not set up")
            Caption("This build has no google-services.json, so sign in and ride data are switched off.")
            RcCard {
                Text("To fix it", style = RcType.Body15Semi, color = Rc.TextPrimary)
                Text(
                    "1. Create a Firebase project and add an Android app with package com.ridecrew.app.\n" +
                        "2. Turn on Email/Password sign-in and create a Firestore database.\n" +
                        "3. Download google-services.json into the app/ folder.\n" +
                        "4. Rebuild. See README.md for the full steps.",
                    style = RcType.Caption13, color = Rc.TextSecondary,
                )
            }
        }
    }
}
