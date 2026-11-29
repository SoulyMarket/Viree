package com.ridecrew.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Design tokens. Every colour in the app comes from here; screens never use raw hex values.
 * Values follow the "dark crimson" design canvas: a black suit with burgundy details.
 */
object Rc {
    // Screen gradients
    val BgStart = Color(0xFF2B0B13)
    val BgMid = Color(0xFF12080A)
    val BgEnd = Color(0xFF050405)

    val AlarmTop = Color(0xFF27080F)
    val AlarmMid = Color(0xFF11080A)

    val CrashTop = Color(0xFF450B16)
    val CrashMid = Color(0xFF1E060B)

    // Surfaces
    val Card = Color(0xFF150D10)
    val Raised = Color(0xFF1F1115)
    val BubbleOther = Color(0xFF251418)
    val BottomBar = Color(0xFF080506)
    val MapBg = Color(0xFF10090B)

    // Borders
    val BorderCard = Color(0xFF2E1B20)
    val BorderInput = Color(0xFF40272E)
    val BorderOutline = Color(0xFF51353D)
    val Divider = Color(0xFF2A171C)

    // Primary (burgundy)
    val Primary = Color(0xFF641220)
    val PrimaryPressed = Color(0xFF521019)
    val BubbleOwn = Primary

    // Accent text and links (dusty rose)
    val Accent = Color(0xFFD4939E)
    val AccentPressed = Color(0xFFE4B4BC)

    // Chips and quick signals
    val ChipBg = Color(0xFF1A0C10)
    val ChipBorder = Color(0xFF541C28)

    // Selected option
    val SelectedBg = Color(0xFF33101A)
    val SelectedBorder = Color(0xFF9C4656)

    val ToggleOn = Color(0xFF571320)

    // Map
    val RouteLine = Color(0xFF963849)

    // Text
    val TextPrimary = Color(0xFFF4F4F5)
    val TextSecondary = Color(0xFFA8A8B0)
    val Placeholder = Color(0xFF9A9AA3)
    val OnPrimary = Color(0xFFFFFFFF)
}
