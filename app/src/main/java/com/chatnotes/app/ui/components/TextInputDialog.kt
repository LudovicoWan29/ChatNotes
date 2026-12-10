package com.chatnotes.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.chatnotes.app.util.PastedUrl
import com.chatnotes.app.util.applyLink
import com.chatnotes.app.util.detectPastedUrl

@Composable
fun TextInputDialog(
    title: String,
    initialValue: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    detectLinks: Boolean = false
) {
    var value by remember { mutableStateOf(initialValue) }
    var pendingLink by remember { mutableStateOf<PastedUrl?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { new ->
                    if (detectLinks) pendingLink = detectPastedUrl(value, new)
                    value = new
                },
                singleLine = false
            )
        },
        confirmButton = {
            DialogConfirmButton(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank()
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    pendingLink?.let { pasted ->
        LinkDialog(
            url = pasted.url,
            onConfirm = { label, url ->
                value = applyLink(value, pasted, label, url)
                pendingLink = null
            },
            onDismiss = { pendingLink = null }
        )
    }
}
