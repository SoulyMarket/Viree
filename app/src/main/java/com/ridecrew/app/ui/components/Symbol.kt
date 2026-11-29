package com.ridecrew.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ridecrew.app.ui.theme.MaterialSymbols

/**
 * Material Symbols (outlined) icon. [name] is the symbol's ligature name, for example
 * "directions_bike". The icon font is bundled, so no network is needed.
 */
@Composable
fun Symbol(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null,
) {
    val sizeSp = with(LocalDensity.current) { size.toSp() }
    Text(
        text = name,
        color = tint,
        textAlign = TextAlign.Center,
        softWrap = false,
        maxLines = 1,
        style = TextStyle(
            fontFamily = MaterialSymbols,
            fontSize = sizeSp,
            lineHeight = sizeSp,
            fontFeatureSettings = "liga",
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
        modifier = modifier
            .size(size)
            .wrapContentSize(Alignment.Center, unbounded = true)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
    )
}
