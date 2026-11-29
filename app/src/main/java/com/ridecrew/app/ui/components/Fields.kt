package com.ridecrew.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType

/**
 * Labelled text input: 12dp radius, 1dp input border, card fill, 48dp minimum height.
 * The label sits above the field in secondary text, as in the design.
 */
@Composable
fun RcTextField(
    label: String?,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    password: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    leadingSymbol: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    errorText: String? = null,
) {
    var showPassword by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
        if (label != null) Text(label, style = RcType.Caption13, color = Rc.TextSecondary)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = RcType.Body15Medium.copy(color = Rc.TextPrimary),
            cursorBrush = SolidColor(Rc.Accent),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
            visualTransformation = if (password && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .background(Rc.Card, RcShapes.Input)
                        .border(BorderStroke(1.dp, if (errorText != null) Rc.RouteLine else Rc.BorderInput), RcShapes.Input)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                ) {
                    if (leadingSymbol != null) Symbol(leadingSymbol, size = 20.dp, tint = Rc.TextSecondary)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(placeholder, style = RcType.Body15, color = Rc.Placeholder)
                        }
                        inner()
                    }
                    if (password) {
                        Box(
                            Modifier
                                .heightIn(min = 32.dp)
                                .then(Modifier.clickableNoRipple { showPassword = !showPassword }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Symbol(if (showPassword) "visibility_off" else "visibility", size = 20.dp, tint = Rc.TextSecondary,
                                contentDescription = if (showPassword) "Hide password" else "Show password")
                        }
                    }
                    trailing?.invoke()
                }
            },
        )
        if (errorText != null) Text(errorText, style = RcType.Caption13, color = Rc.Accent)
    }
}
