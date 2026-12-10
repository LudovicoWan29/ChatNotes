package com.chatnotes.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.MAX_STARS
import com.chatnotes.app.data.TableColumn
import com.chatnotes.app.data.TableColumnType
import com.chatnotes.app.ui.theme.chatColors
import com.chatnotes.app.util.DateTimeUtils
import androidx.compose.runtime.mutableStateListOf

/** Add/edit dialog for a table-chat row: one field per column, with a date picker for date columns. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableRowDialog(
    title: String,
    columns: List<TableColumn>,
    initialValues: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    val values = remember(columns) {
        mutableStateListOf(*Array(columns.size) { index -> initialValues.getOrElse(index) { "" } })
    }
    var datePickerIndex by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                columns.forEachIndexed { index, column ->
                    if (column.columnType == TableColumnType.STARS) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(
                                text = column.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.chatColors.secondaryText
                            )
                            val rating = values[index].toIntOrNull() ?: 0
                            Row {
                                for (star in 1..MAX_STARS) {
                                    IconButton(onClick = {
                                        values[index] = (if (rating == star) 0 else star).toString()
                                    }) {
                                        Icon(
                                            imageVector = if (star <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                                            contentDescription = null,
                                            tint = MaterialTheme.chatColors.primary
                                        )
                                    }
                                }
                            }
                        }
                    } else if (column.columnType == TableColumnType.DATE) {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            OutlinedTextField(
                                value = values[index],
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(column.name) },
                                placeholder = { Text("Select date") },
                                trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.chatColors.primaryText,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.chatColors.secondaryText,
                                    disabledTrailingIconColor = MaterialTheme.chatColors.secondaryText,
                                    disabledPlaceholderColor = MaterialTheme.chatColors.placeholder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { datePickerIndex = index }
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = values[index],
                            onValueChange = { values[index] = it },
                            singleLine = true,
                            label = { Text(column.name) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.chatColors.primaryText,
                                unfocusedTextColor = MaterialTheme.chatColors.primaryText,
                                focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                                unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            DialogConfirmButton(onClick = { onConfirm(values.toList()) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    datePickerIndex?.let { index ->
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeUtils.parseSimpleDateOrNull(values[index])
        )
        DatePickerDialog(
            onDismissRequest = { datePickerIndex = null },
            confirmButton = {
                DialogConfirmButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        values[index] = DateTimeUtils.formatSimpleDate(millis)
                    }
                    datePickerIndex = null
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { datePickerIndex = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
