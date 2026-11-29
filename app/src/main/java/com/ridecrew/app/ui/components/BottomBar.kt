package com.ridecrew.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcType

data class BottomTab(val route: String, val label: String, val icon: String)

/** Rides, Chats, Map and Profile. Bar fill #080506 with a 1dp divider on top. */
@Composable
fun RcBottomBar(tabs: List<BottomTab>, selectedRoute: String?, onSelect: (BottomTab) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Rc.BottomBar)
            .drawBehind { drawLine(Rc.Divider, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        tabs.forEach { tab -> TabItem(tab, selected = tab.route == selectedRoute) { onSelect(tab) } }
    }
}

@Composable
private fun RowScope.TabItem(tab: BottomTab, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) Rc.Accent else Rc.TextSecondary
    Column(
        Modifier
            .weight(1f)
            .heightIn(min = 56.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Symbol(tab.icon, size = 24.dp, tint = color)
        Text(tab.label, style = if (selected) RcType.Caption12.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) else RcType.Caption12, color = color)
    }
}
