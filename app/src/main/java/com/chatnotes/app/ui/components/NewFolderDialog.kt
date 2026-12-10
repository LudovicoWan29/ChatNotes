package com.chatnotes.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chatnotes.app.ui.theme.chatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, showInMainLists: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var showInMainLists by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New folder") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showInMainLists = !showInMainLists }
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = showInMainLists, onCheckedChange = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Show its notes in the main lists",
                        color = MaterialTheme.chatColors.primaryText,
                        modifier = Modifier.weight(1f)
                    )
                    val tooltipState = rememberTooltipState(isPersistent = true)
                    val scope = rememberCoroutineScope()
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                        tooltip = {
                            PlainTooltip {
                                Text("Turn off to see them only inside the folder (search still finds them).")
                            }
                        },
                        state = tooltipState
                    ) {
                        IconButton(onClick = { scope.launch { tooltipState.show() } }) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "More info",
                                tint = MaterialTheme.chatColors.secondaryText
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            DialogConfirmButton(onClick = { onCreate(name, showInMainLists) }, enabled = name.isNotBlank()) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
