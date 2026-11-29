package com.ridecrew.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ridecrew.app.R

/** Space Grotesk (600, 700) for headings and big numbers. Bundled variable font. */
val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.space_grotesk_variable, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

/** Inter (400, 500, 600) for everything else. Bundled variable font. */
val Inter = FontFamily(
    Font(R.font.inter_variable, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter_variable, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
)

/** Material Symbols (outlined) icon font. Icons are drawn from ligature names such as "home". */
val MaterialSymbols = FontFamily(Font(R.font.material_symbols_outlined))

private val NoPad = PlatformTextStyle(includeFontPadding = false)

/** Named text styles from the design spec: title 26-28, section 17, body 15, caption 12-13. */
object RcType {
    val Title28 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, platformStyle = NoPad)
    val Title26 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, platformStyle = NoPad)
    val Heading22 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, platformStyle = NoPad)
    val Section17 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp, platformStyle = NoPad)
    val Stat30 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp, platformStyle = NoPad)
    val Clock84 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 84.sp, lineHeight = 88.sp, platformStyle = NoPad)
    val Countdown88 = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 88.sp, lineHeight = 92.sp, platformStyle = NoPad)

    val Body15 = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp, platformStyle = NoPad)
    val Body15Medium = Body15.copy(fontWeight = FontWeight.Medium)
    val Body15Semi = Body15.copy(fontWeight = FontWeight.SemiBold)
    val Button = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, platformStyle = NoPad)
    val Caption13 = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp, platformStyle = NoPad)
    val Caption13Semi = Caption13.copy(fontWeight = FontWeight.SemiBold)
    val Caption12 = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, platformStyle = NoPad)
}

val RcTypography = Typography(
    displayLarge = RcType.Clock84,
    headlineLarge = RcType.Title28,
    headlineMedium = RcType.Title26,
    headlineSmall = RcType.Heading22,
    titleLarge = RcType.Heading22,
    titleMedium = RcType.Section17,
    titleSmall = RcType.Body15Semi,
    bodyLarge = RcType.Body15,
    bodyMedium = RcType.Body15,
    bodySmall = RcType.Caption13,
    labelLarge = RcType.Button,
    labelMedium = RcType.Caption13Semi,
    labelSmall = RcType.Caption12,
)
