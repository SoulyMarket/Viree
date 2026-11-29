package com.ridecrew.app.ui.screens.friends

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecrew.app.appViewModel
import com.ridecrew.app.data.model.PublicProfile
import com.ridecrew.app.ui.components.BackBar
import com.ridecrew.app.ui.components.Caption
import com.ridecrew.app.ui.components.EmptyState
import com.ridecrew.app.ui.components.LoadingBox
import com.ridecrew.app.ui.components.NoticeBanner
import com.ridecrew.app.ui.components.OutlineButton
import com.ridecrew.app.ui.components.PrimaryButton
import com.ridecrew.app.ui.components.RcCard
import com.ridecrew.app.ui.components.RcDialog
import com.ridecrew.app.ui.components.RcTextField
import com.ridecrew.app.ui.components.ScreenBackground
import com.ridecrew.app.ui.components.ScreenTitle
import com.ridecrew.app.ui.components.SectionHeading
import com.ridecrew.app.ui.components.Symbol
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType

@Composable
fun FriendsScreen(onBack: () -> Unit, onPlanRide: () -> Unit) {
    val vm = appViewModel { FriendsViewModel(it) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    var blockTarget by remember { mutableStateOf<PublicProfile?>(null) }
    var reportTarget by remember { mutableStateOf<PublicProfile?>(null) }
    var reportReason by remember { mutableStateOf("") }

    ScreenBackground {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BackBar(onBack)
                ScreenTitle("Friends")

                RcTextField(
                    "Find riders", ui.query, vm::setQuery,
                    placeholder = "Exact username or phone number",
                    imeAction = ImeAction.Search, onImeAction = vm::search,
                    leadingSymbol = "search",
                    trailing = {
                        Box(Modifier.size(40.dp).clickable { vm.search() }, contentAlignment = Alignment.Center) {
                            Symbol("arrow_forward", size = 22.dp, tint = Rc.Accent, contentDescription = "Search")
                        }
                    },
                )
                Caption("You can only find a rider by their exact username or phone number.")

                ui.message?.let { NoticeBanner(it, icon = "check_circle") }
                ui.error?.let { NoticeBanner(it, icon = "error") }

                if (ui.searching) LoadingBox(message = "Searching...")
                ui.results?.let { results ->
                    SectionHeading("Search results")
                    if (results.isEmpty()) {
                        RcCard(shape = RcShapes.CardSmall) {
                            Text("No rider found", style = RcType.Body15Semi, color = Rc.TextPrimary)
                            Caption("Check the spelling, or ask them for their exact username.")
                        }
                    }
                    results.forEach { p ->
                        val isFriend = ui.friends.any { it.id == p.id }
                        val sent = p.id in ui.sentTo
                        PersonCard(p, subtitle = "@${p.username}${if (p.city.isNotBlank()) " · ${p.city}" else ""}") {
                            when {
                                isFriend -> Caption("Already friends", color = Rc.Accent)
                                sent -> Caption("Request sent", color = Rc.Accent)
                                else -> OutlineButton("Send friend request", { vm.sendRequest(p) }, Modifier.weight(1f), icon = "person_add")
                            }
                        }
                    }
                }

                SectionHeading("Friend requests")
                if (ui.incoming.isEmpty()) {
                    RcCard(shape = RcShapes.CardSmall) { Caption("No new requests") }
                }
                ui.incoming.forEach { r ->
                    RcCard(shape = RcShapes.CardSmall) {
                        Text(r.fromName.ifBlank { "A rider" }, style = RcType.Body15Semi, color = Rc.TextPrimary)
                        Caption(if (r.fromUsername.isNotBlank()) "@${r.fromUsername} wants to be friends" else "Wants to be friends")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrimaryButton("Accept", { vm.accept(r) }, Modifier.weight(1f), height = 48.dp)
                            OutlineButton("Decline", { vm.decline(r) }, Modifier.weight(1f))
                        }
                    }
                }

                SectionHeading("Your friends")
                if (!ui.loadedFriends) LoadingBox()
                else if (ui.friends.isEmpty()) {
                    EmptyState("group", "No friends yet", "Search for a rider above, then send a request.")
                }
                ui.friends.forEach { p ->
                    PersonCard(p, subtitle = "Friend${if (p.city.isNotBlank()) " · ${p.city}" else ""}") {
                        OutlineButton("Block", { blockTarget = p }, Modifier.weight(1f), icon = "block")
                        OutlineButton("Report", { reportTarget = p; reportReason = "" }, Modifier.weight(1f), icon = "flag")
                    }
                }

                if (ui.blocked.isNotEmpty()) {
                    SectionHeading("Blocked riders")
                    ui.blocked.forEach { p ->
                        PersonCard(p, subtitle = "Blocked. They can't invite you or find you.") {
                            OutlineButton("Unblock", { vm.unblock(p) }, Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                PrimaryButton("Plan a ride with friends", onPlanRide, icon = "add")
            }
        }
    }

    blockTarget?.let { p ->
        RcDialog(
            title = "Block ${p.name}?",
            onDismiss = { blockTarget = null },
            confirmText = "Block",
            onConfirm = { vm.block(p); blockTarget = null },
        ) {
            Text(
                "They will be removed from your friends, can't invite you to rides, and won't see you in search.",
                style = RcType.Body15, color = Rc.TextSecondary,
            )
        }
    }
    reportTarget?.let { p ->
        RcDialog(
            title = "Report ${p.name}",
            onDismiss = { reportTarget = null },
            confirmText = "Send report",
            confirmEnabled = reportReason.isNotBlank(),
            onConfirm = { vm.report(p, reportReason); reportTarget = null },
        ) {
            RcTextField("What happened?", reportReason, { reportReason = it }, placeholder = "Describe the problem", singleLine = false, minLines = 3)
        }
    }
}

@Composable
private fun PersonCard(p: PublicProfile, subtitle: String, actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    RcCard(shape = RcShapes.CardSmall) {
        Text(p.name.ifBlank { "Rider" }, style = RcType.Body15Semi, color = Rc.TextPrimary)
        Caption(subtitle)
        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}
