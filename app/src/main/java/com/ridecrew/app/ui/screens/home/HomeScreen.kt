package com.ridecrew.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecrew.app.appViewModel
import com.ridecrew.app.data.model.MemberStatus
import com.ridecrew.app.data.model.RoadMode
import com.ridecrew.app.data.model.Ride
import com.ridecrew.app.ui.components.Caption
import com.ridecrew.app.ui.components.DashedButton
import com.ridecrew.app.ui.components.EmptyState
import com.ridecrew.app.ui.components.ErrorState
import com.ridecrew.app.ui.components.LoadingBox
import com.ridecrew.app.ui.components.NoticeBanner
import com.ridecrew.app.ui.components.OutlineButton
import com.ridecrew.app.ui.components.PrimaryButton
import com.ridecrew.app.ui.components.RcCard
import com.ridecrew.app.ui.components.ScreenBackground
import com.ridecrew.app.ui.components.ScreenTitle
import com.ridecrew.app.ui.components.SectionHeading
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType
import com.ridecrew.app.util.Formatters

@Composable
fun HomeScreen(onOpenRide: (String) -> Unit, onPlanRide: () -> Unit, onOpenLive: (String) -> Unit) {
    val vm = appViewModel { HomeViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()

    ScreenBackground {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Caption("RIDECREW")
                ScreenTitle("Your rides", large = true)
            }

            ui.message?.let { NoticeBanner(it, icon = "check_circle") }

            when {
                ui.loading -> LoadingBox(message = "Loading your rides...")
                ui.error != null && ui.nextRide == null && ui.invitations.isEmpty() -> ErrorState(ui.error!!, onRetry = vm::retry)
                else -> {
                    ui.error?.let { NoticeBanner(it, icon = "error") }

                    ui.activeRide?.let { ride ->
                        RcCard(fill = Rc.SelectedBg, borderColor = Rc.SelectedBorder, borderWidth = 2.dp) {
                            Text("RIDE IN PROGRESS", style = RcType.Caption13Semi, color = Rc.Accent)
                            Text(ride.title, style = RcType.Heading22, color = Rc.TextPrimary)
                            PrimaryButton("Back to live ride", { onOpenLive(ride.id) }, icon = "navigation")
                        }
                    }

                    ui.nextRide?.let { ride -> NextRideCard(ride, onOpen = { onOpenRide(ride.id) }) }

                    if (ui.invitations.isNotEmpty()) {
                        SectionHeading("Invitations")
                        ui.invitations.forEach { ride ->
                            RcCard(shape = RcShapes.Card) {
                                Text(ride.title, style = RcType.Body15Semi.copy(fontSize = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp)), color = Rc.TextPrimary)
                                Caption("${ride.members[ride.leaderId]?.name ?: "A friend"} invited you · ${Formatters.dayTime(ride.startMillis)}")
                                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PrimaryButton("Accept", { vm.respond(ride, true) }, Modifier.weight(1f), height = 48.dp)
                                    OutlineButton("Decline", { vm.respond(ride, false) }, Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (ui.upcoming.isNotEmpty()) {
                        SectionHeading("Upcoming rides")
                        ui.upcoming.forEach { ride ->
                            RcCard(onClick = { onOpenRide(ride.id) }, shape = RcShapes.CardSmall) {
                                Text(ride.title, style = RcType.Body15Semi, color = Rc.TextPrimary)
                                Caption("${Formatters.dayTime(ride.startMillis)} · ${rideModeLabel(ride)}")
                            }
                        }
                    }

                    if (ui.nextRide == null && ui.invitations.isEmpty() && ui.activeRide == null) {
                        EmptyState(
                            "two_wheeler", "No rides yet",
                            "Plan a ride and invite your friends, or wait for an invitation to show up here.",
                        )
                    }

                    DashedButton("Plan a new ride", onPlanRide)
                }
            }
        }
    }
}

private fun rideModeLabel(ride: Ride): String = ride.route?.let { RoadMode.label(it.mode) } ?: "Route not set"

@Composable
private fun NextRideCard(ride: Ride, onOpen: () -> Unit) {
    val inNames = ride.members.values.count { it.status in IN_STATUSES }
    val pending = ride.members.values.filter { it.status == MemberStatus.INVITED }.map { it.name.ifBlank { "Rider" } }
    RcCard(
        fill = Rc.Raised, borderColor = Rc.BorderInput, shape = RcShapes.Card,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("NEXT RIDE · ${Formatters.shortDayTime(ride.startMillis)}", style = RcType.Caption13Semi, color = Rc.Accent)
            Text(ride.title, style = RcType.Heading22, color = Rc.TextPrimary)
            Caption("${rideModeLabel(ride)} · from ${ride.start.name.ifBlank { "your start point" }}", color = Rc.TextSecondary)
            Caption(
                if (pending.isEmpty()) "$inNames in" else "$inNames in · ${pending.size} pending: ${pending.joinToString(", ")}",
                color = Rc.TextSecondary,
            )
            PrimaryButton("Open ride", onOpen, height = 48.dp)
        }
    }
}
