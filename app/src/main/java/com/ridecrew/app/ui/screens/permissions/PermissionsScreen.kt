package com.ridecrew.app.ui.screens.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.ridecrew.app.ui.components.BackBar
import com.ridecrew.app.ui.components.Caption
import com.ridecrew.app.ui.components.OutlineButton
import com.ridecrew.app.ui.components.PrimaryButton
import com.ridecrew.app.ui.components.RcCard
import com.ridecrew.app.ui.components.ScreenBackground
import com.ridecrew.app.ui.components.ScreenTitle
import com.ridecrew.app.ui.components.Symbol
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType
import com.ridecrew.app.util.PermissionChecks

private class PermissionItem(
    val id: String,
    val icon: String,
    val title: String,
    val why: String,
    val isGranted: (Context) -> Boolean,
    /** Opens the system dialog or settings page for this permission. */
    val request: () -> Unit,
    val grantedLabel: String = "Allowed",
    val deniedLabel: String = "Fix",
)

/**
 * Explains each permission and asks for it. Runtime permissions use the system dialog;
 * the special ones (exact alarms, full-screen intents, battery) open the right Settings page.
 * Status is re-checked every time the screen resumes, so it is always current.
 */
@Composable
fun PermissionsScreen(onboarding: Boolean, onBack: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { tick++ }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    val smsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { tick++ }

    fun openSettings(intent: Intent) {
        try { settingsLauncher.launch(intent) } catch (e: Exception) { /* No settings page for this on the device. */ }
    }

    val items = remember {
        listOf(
            PermissionItem(
                "location", "my_location", "Location",
                "Shows you on the group map during a ride and sends your position with a crash alert.",
                PermissionChecks::hasLocation,
                { locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) },
            ),
            PermissionItem(
                "notifications", "notifications", "Notifications",
                "Ride invitations, the ride alarm and crash alerts from your party.",
                PermissionChecks::hasNotifications,
                {
                    if (Build.VERSION.SDK_INT >= 33) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                },
            ),
            PermissionItem(
                "sms", "sms", "SMS",
                "Texts your emergency contacts with your location if you crash and don't answer.",
                PermissionChecks::hasSms,
                { smsLauncher.launch(Manifest.permission.SEND_SMS) },
            ),
            PermissionItem(
                "alarms", "alarm", "Exact alarms",
                "Rings the ride alarm at the exact start time, even when the phone is idle.",
                PermissionChecks::canScheduleExactAlarms,
                { openSettings(PermissionChecks.exactAlarmSettingsIntent(context)) },
            ),
            PermissionItem(
                "fullscreen", "fullscreen", "Full-screen alerts",
                "Lets the ride alarm and crash alert appear over the lock screen (Android 14 and newer).",
                PermissionChecks::canUseFullScreenIntent,
                { openSettings(PermissionChecks.fullScreenIntentSettingsIntent(context)) },
            ),
            PermissionItem(
                "battery", "battery_saver", "Ignore battery optimisation",
                "Keeps crash detection and location sharing running during a long ride.",
                PermissionChecks::ignoresBatteryOptimisation,
                { openSettings(PermissionChecks.batteryOptimisationIntent(context)) },
                grantedLabel = "Unrestricted", deniedLabel = "Allow",
            ),
        )
    }

    // "Set up all" walks through the list one item at a time. Each item is tried once per run.
    var running by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(running, tick) {
        if (!running) return@LaunchedEffect
        val next = items.firstOrNull { !it.isGranted(context) && it.id !in attempted }
        if (next == null) {
            running = false
        } else {
            attempted = attempted + next.id
            next.request()
        }
    }

    val allGranted = items.all { tick >= 0 && it.isGranted(context) }

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onboarding) Spacer(Modifier.height(24.dp)) else BackBar(onBack)
                ScreenTitle("Permissions")
                Caption("RideCrew needs these to keep you safe on the road. Anything you skip shows as off, and you can fix it here later.")

                items.forEach { item ->
                    val granted = tick >= 0 && item.isGranted(context)
                    RcCard(shape = RcShapes.CardSmall) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Symbol(item.icon, size = 24.dp, tint = if (granted) Rc.Accent else Rc.TextSecondary)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.title, style = RcType.Body15Semi, color = Rc.TextPrimary)
                                Text(item.why, style = RcType.Caption12, color = Rc.TextSecondary)
                            }
                        }
                        Row(
                            Modifier.padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Symbol(if (granted) "check_circle" else "cancel", size = 18.dp, tint = if (granted) Rc.Accent else Rc.TextSecondary)
                            Text(
                                if (granted) item.grantedLabel else "Off",
                                style = RcType.Caption13Semi,
                                color = if (granted) Rc.Accent else Rc.TextSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            if (!granted) OutlineButton(item.deniedLabel, { item.request() }, icon = "build")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!allGranted) {
                    PrimaryButton("Allow everything, one by one", { attempted = emptySet(); running = true }, icon = "verified_user")
                    if (onboarding) OutlineButton("Continue anyway", onDone, Modifier.fillMaxWidth(), height = 48.dp)
                } else {
                    PrimaryButton(if (onboarding) "Finish" else "Done", if (onboarding) onDone else onBack)
                }
            }
        }
    }
}
