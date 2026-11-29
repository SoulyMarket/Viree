package com.ridecrew.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType

/** Click handler without a ripple, used for small inline touch areas. */
@Composable
fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier, large: Boolean = false) {
    Text(text, style = if (large) RcType.Title28 else RcType.Title26, color = Rc.TextPrimary, modifier = modifier)
}

@Composable
fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, style = RcType.Section17, color = Rc.TextPrimary, modifier = modifier.padding(top = 4.dp))
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier, color: Color = Rc.TextSecondary, align: TextAlign? = null) {
    Text(text, style = RcType.Caption13, color = color, modifier = modifier, textAlign = align)
}

/** Standard card: 18dp radius, card fill, 1dp card border. */
@Composable
fun RcCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    fill: Color = Rc.Card,
    borderColor: Color = Rc.BorderCard,
    borderWidth: androidx.compose.ui.unit.Dp = 1.dp,
    shape: Shape = RcShapes.Card,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(fill, shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

/** "Back" link at the top of a sub-screen, as in the design. */
@Composable
fun BackBar(onBack: () -> Unit, modifier: Modifier = Modifier, label: String = "Back", trailing: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        TextLink(label, onBack, icon = "chevron_left", color = Rc.TextPrimary)
        Box(Modifier.weight(1f))
        trailing()
    }
}

/**
 * On/Off pill from the design: 64dp wide, 48dp tall, burgundy when on.
 * [labelOn] and [labelOff] let the same control read "Done/Check", "Saved/Get" and so on.
 */
@Composable
fun RcToggle(
    on: Boolean,
    onChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelOn: String = "On",
    labelOff: String = "Off",
) {
    Box(
        modifier = modifier
            .width(68.dp)
            .heightIn(min = 48.dp)
            .background(if (on) Rc.ToggleOn else Rc.Raised, RcShapes.Pill)
            .border(BorderStroke(1.dp, Rc.ChipBorder), RcShapes.Pill)
            .clickable(enabled = enabled, role = Role.Switch) { onChange(!on) }
            .semantics {
                this.contentDescription = contentDescription
                stateDescription = if (on) labelOn else labelOff
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (on) labelOn else labelOff,
            style = RcType.Caption13Semi,
            color = if (enabled) Rc.OnPrimary else Rc.TextSecondary,
        )
    }
}

/** Card row with a title, a caption and a trailing control. Used for settings and checklists. */
@Composable
fun SettingRow(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    RcCard(modifier, onClick = onClick, shape = RcShapes.CardSmall) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = RcType.Body15Semi.copy(fontSize = 14.sp), color = Rc.TextPrimary)
                if (subtitle != null) Text(subtitle, style = RcType.Caption12, color = Rc.TextSecondary)
            }
            trailing()
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier, message: String = "Loading...") {
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CircularProgressIndicator(Modifier.size(28.dp), color = Rc.Accent, strokeWidth = 3.dp)
        Caption(message)
    }
}

@Composable
fun EmptyState(
    icon: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Symbol(icon, size = 36.dp, tint = Rc.Accent)
        Text(title, style = RcType.Section17, color = Rc.TextPrimary, textAlign = TextAlign.Center)
        Text(message, style = RcType.Caption13, color = Rc.TextSecondary, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            TextLink(actionLabel, onAction)
        }
    }
}

@Composable
fun ErrorState(message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Symbol("error", size = 32.dp, tint = Rc.Accent)
        Text("Something went wrong", style = RcType.Section17, color = Rc.TextPrimary)
        Text(message, style = RcType.Caption13, color = Rc.TextSecondary, textAlign = TextAlign.Center)
        if (onRetry != null) TextLink("Try again", onRetry)
    }
}

/** Small inline banner for form errors and notices. */
@Composable
fun NoticeBanner(text: String, modifier: Modifier = Modifier, icon: String = "info") {
    Row(
        modifier
            .fillMaxWidth()
            .background(Rc.ChipBg, RcShapes.Input)
            .border(BorderStroke(1.dp, Rc.ChipBorder), RcShapes.Input)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Symbol(icon, size = 20.dp, tint = Rc.Accent)
        Text(text, style = RcType.Caption13, color = Rc.TextPrimary, modifier = Modifier.weight(1f))
    }
}

/** Placeholder content for routes that are built in a later phase. */
@Composable
fun PlaceholderScreen(title: String, onBack: (() -> Unit)? = null) {
    ScreenBackground {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onBack != null) BackBar(onBack)
            ScreenTitle(title)
            Caption("This screen is not built yet.")
        }
    }
}
