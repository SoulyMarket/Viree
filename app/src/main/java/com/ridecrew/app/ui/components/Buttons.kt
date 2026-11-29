package com.ridecrew.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType

/** Primary action: burgundy, 16dp radius, 52dp tall, white label. Darkens while pressed. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: String? = null,
    height: Dp = 52.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (enabled) 1f else 0.45f)
            .background(if (pressed) Rc.PrimaryPressed else Rc.Primary, RcShapes.Button)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = Rc.OnPrimary, strokeWidth = 2.5.dp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (icon != null) Symbol(icon, size = 20.dp, tint = Rc.OnPrimary)
                Text(text, style = RcType.Button, color = Rc.OnPrimary, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Secondary action: transparent with an outline border. At least 48dp tall. */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: String? = null,
    contentColor: Color = Rc.TextPrimary,
    shape: RoundedCornerShape = RcShapes.ButtonSmall,
    height: Dp = 48.dp,
) {
    Box(
        modifier = modifier
            .heightIn(min = height)
            .alpha(if (enabled) 1f else 0.45f)
            .border(BorderStroke(1.dp, Rc.BorderOutline), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) Symbol(icon, size = 20.dp, tint = contentColor)
            Text(text, style = RcType.Button.copy(fontSize = 14.sp), color = contentColor, textAlign = TextAlign.Center)
        }
    }
}


/** Dusty-rose text button, 48dp minimum touch target. */
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Rc.Accent,
    icon: String? = null,
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Symbol(icon, size = 20.dp, tint = color)
        Text(text, style = RcType.Button.copy(fontSize = 14.sp), color = color)
    }
}

/** Dashed-outline "+ Plan a new ride" style button. */
@Composable
fun DashedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: String? = "add") {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(Rc.ChipBg, RcShapes.Button)
            .drawBehind {
                drawRoundRect(
                    color = Rc.ChipBorder,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                )
            }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) Symbol(icon, size = 20.dp, tint = Rc.TextPrimary)
            Text(text, style = RcType.Button, color = Rc.TextPrimary)
        }
    }
}

/** Fully rounded quick-signal chip (Need fuel, Wait for me...). 48dp minimum height. */
@Composable
fun QuickChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(if (selected) Rc.SelectedBg else Rc.ChipBg, RcShapes.Pill)
            .border(BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Rc.SelectedBorder else Rc.ChipBorder), RcShapes.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = RcType.Caption13.copy(fontWeight = FontWeight.Medium), color = Rc.TextPrimary, textAlign = TextAlign.Center)
    }
}
