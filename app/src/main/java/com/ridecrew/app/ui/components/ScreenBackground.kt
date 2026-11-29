package com.ridecrew.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.ridecrew.app.ui.theme.Rc
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class ScreenBg { Default, Alarm, Crash }

/**
 * Builds a gradient that matches CSS `linear-gradient(<angle>deg, ...)`, so the 160 degree
 * background in the design renders the same way on any screen size.
 */
internal fun cssAngleBrush(angleDeg: Float, size: Size, vararg stops: Pair<Float, Color>): Brush {
    val a = Math.toRadians(angleDeg.toDouble())
    val dx = sin(a).toFloat()
    val dy = (-cos(a)).toFloat()
    val len = abs(size.width * dx) + abs(size.height * dy)
    val center = Offset(size.width / 2f, size.height / 2f)
    val dir = Offset(dx, dy)
    return Brush.linearGradient(
        colorStops = stops,
        start = center - dir * (len / 2f),
        end = center + dir * (len / 2f),
    )
}

/**
 * Every screen draws this gradient edge to edge (behind the transparent system bars).
 * [insets] pads the content away from bars and the keyboard, but not the gradient itself.
 */
@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    kind: ScreenBg = ScreenBg.Default,
    insets: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Rc.BgEnd)
            .drawBehind {
                val brush = when (kind) {
                    ScreenBg.Default -> cssAngleBrush(
                        160f, size,
                        0f to Rc.BgStart, 0.45f to Rc.BgMid, 1f to Rc.BgEnd,
                    )
                    ScreenBg.Alarm -> Brush.verticalGradient(
                        0f to Rc.AlarmTop, 0.45f to Rc.AlarmMid, 1f to Rc.BgEnd,
                    )
                    ScreenBg.Crash -> Brush.verticalGradient(
                        0f to Rc.CrashTop, 0.55f to Rc.CrashMid, 1f to Rc.BgEnd,
                    )
                }
                drawRect(brush)
            }
            .then(if (insets) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier),
        content = content,
    )
}
