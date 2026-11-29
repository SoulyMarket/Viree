package com.ridecrew.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ridecrew.app.ui.theme.Rc
import com.ridecrew.app.ui.theme.RcShapes
import com.ridecrew.app.ui.theme.RcType

/** Themed dialog used for confirmations and short forms. */
@Composable
fun RcDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String = "Cancel",
    confirmEnabled: Boolean = true,
    content: @Composable () -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RcShapes.Card,
        containerColor = Rc.Raised,
        titleContentColor = Rc.TextPrimary,
        textContentColor = Rc.TextSecondary,
        title = { Text(title, style = RcType.Heading22.copy(fontSize = RcType.Section17.fontSize), color = Rc.TextPrimary) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { content() } },
        confirmButton = {
            TextLink(confirmText, onClick = { if (confirmEnabled) onConfirm() }, color = if (confirmEnabled) Rc.Accent else Rc.TextSecondary)
        },
        dismissButton = { TextLink(dismissText, onDismiss, color = Rc.TextSecondary) },
    )
}
