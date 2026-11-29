package com.ridecrew.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcType
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val CONFIRM_THRESHOLD = 0.9f

/**
 * Reusable slide-to-confirm control.
 *
 * A full-width rounded track in the primary colour with a 56dp white thumb that has a 6dp ring
 * (#521019). Dragging past 90% confirms, with haptic feedback. Letting go earlier springs the thumb back.
 * Screen readers get a "confirm" custom action, because dragging is not possible with TalkBack.
 */
@Composable
fun SlideToConfirm(
    label: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    trackColor: Color = Rc.Primary,
    trackBorder: BorderStroke? = null,
    enabled: Boolean = true,
) {
    val thumb = 56.dp
    val ring = 6.dp
    val trackHeight = thumb + ring * 2
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val offsetPx = remember { Animatable(0f) }
    var trackWidthPx by mutableIntStateOf(0)
    val density = LocalDensity.current
    val thumbPx = with(density) { (thumb + ring * 2).toPx() }
    val maxTravel = (trackWidthPx - thumbPx).coerceAtLeast(1f)
    val progress = (offsetPx.value / maxTravel).coerceIn(0f, 1f)

    // Reset when the label changes (for example "I'm okay" -> "I'm safe, tell everyone").
    LaunchedEffect(label) { offsetPx.snapTo(0f) }

    fun confirm() {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onConfirm()
        scope.launch { offsetPx.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .alpha(if (enabled) 1f else 0.45f)
            .background(trackColor, CircleShape)
            .then(if (trackBorder != null) Modifier.border(trackBorder, CircleShape) else Modifier)
            .onSizeChanged { trackWidthPx = it.width }
            .semantics {
                contentDescription = label
                customActions = listOf(CustomAccessibilityAction(label) { if (enabled) { confirm(); true } else false })
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = RcType.Body15Semi.copy(fontSize = RcType.Button.fontSize),
            color = Rc.OnPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = trackHeight, end = 20.dp)
                .alpha(1f - progress),
        )
        Box(
            Modifier
                .offset { IntOffset(offsetPx.value.roundToInt(), 0) }
                .size(thumb + ring * 2)
                .background(Rc.PrimaryPressed, CircleShape)
                .padding(ring)
                .background(Rc.OnPrimary, CircleShape)
                .pointerInput(enabled, maxTravel) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetPx.value / maxTravel >= CONFIRM_THRESHOLD) confirm()
                            else scope.launch { offsetPx.animateTo(0f, spring(stiffness = Spring.StiffnessMedium)) }
                        },
                        onDragCancel = { scope.launch { offsetPx.animateTo(0f, spring()) } },
                    ) { change, dragAmount ->
                        change.consume()
                        scope.launch { offsetPx.snapTo((offsetPx.value + dragAmount).coerceIn(0f, maxTravel)) }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Symbol("chevron_right", size = 28.dp, tint = Rc.PrimaryPressed)
        }
    }
}
