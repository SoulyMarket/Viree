package com.ridecrew.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Shape tokens: cards 14-20dp, inputs 12dp, primary buttons 16dp, pills fully rounded. */
object RcShapes {
    val Card = RoundedCornerShape(18.dp)
    val CardSmall = RoundedCornerShape(14.dp)
    val Input = RoundedCornerShape(12.dp)
    val Button = RoundedCornerShape(16.dp)
    val ButtonSmall = RoundedCornerShape(12.dp)
    val Pill = RoundedCornerShape(percent = 50)
}

private val RcColorScheme = darkColorScheme(
    primary = Rc.Primary,
    onPrimary = Rc.OnPrimary,
    primaryContainer = Rc.SelectedBg,
    onPrimaryContainer = Rc.TextPrimary,
    secondary = Rc.Accent,
    onSecondary = Rc.OnPrimary,
    secondaryContainer = Rc.Raised,
    onSecondaryContainer = Rc.TextPrimary,
    tertiary = Rc.RouteLine,
    background = Rc.BgEnd,
    onBackground = Rc.TextPrimary,
    surface = Rc.Card,
    onSurface = Rc.TextPrimary,
    surfaceVariant = Rc.Raised,
    onSurfaceVariant = Rc.TextSecondary,
    surfaceContainer = Rc.Card,
    surfaceContainerHigh = Rc.Raised,
    surfaceContainerHighest = Rc.Raised,
    surfaceContainerLow = Rc.Card,
    surfaceContainerLowest = Rc.BgEnd,
    outline = Rc.BorderOutline,
    outlineVariant = Rc.BorderCard,
    error = Rc.RouteLine,
    onError = Rc.OnPrimary,
    errorContainer = Rc.CrashTop,
    onErrorContainer = Rc.TextPrimary,
)

private val RcMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RcShapes.Input,
    medium = RcShapes.CardSmall,
    large = RcShapes.Card,
    extraLarge = RoundedCornerShape(24.dp),
)

/** The app is dark only. There is deliberately no light theme. */
@Composable
fun RideCrewTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RcColorScheme,
        typography = RcTypography,
        shapes = RcMaterialShapes,
        content = content,
    )
}
