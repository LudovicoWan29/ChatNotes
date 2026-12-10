package com.chatnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.MAX_TABLE_COLUMNS
import com.chatnotes.app.data.MAX_TAGS_PER_CHAT
import com.chatnotes.app.data.MIN_TABLE_COLUMNS
import com.chatnotes.app.data.Tag
import com.chatnotes.app.data.TableColumnSpec
import com.chatnotes.app.data.TableColumnType
import com.chatnotes.app.ui.theme.chatColors

@Composable
fun NewChatDialog(
    tags: List<Tag>,
    type: String = ChatType.NOTE,
    onDismiss: () -> Unit,
    onCreateTag: ((name: String, color: Int, onCreated: (Long) -> Unit) -> Unit)? = null,
    onManageTags: (() -> Unit)? = null,
    onCreate: (title: String, emoji: String, tagIds: List<Long>, columns: List<TableColumnSpec>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf<String?>(CHAT_ICON_OPTIONS.first().emoji) }
    var selectedTagIds by remember { mutableStateOf(emptySet<Long>()) }
    var showTagPicker by remember { mutableStateOf(false) }
    var columnCount by remember { mutableStateOf(MIN_TABLE_COLUMNS) }
    val columnNames = remember { mutableStateListOf(*Array(MAX_TABLE_COLUMNS) { "" }) }
    val columnTypes = remember { mutableStateListOf(*Array(MAX_TABLE_COLUMNS) { TableColumnType.TEXT }) }

    if (showTagPicker) {
        TagPickerDialog(
            title = "Tags",
            tags = tags,
            selectedTagIds = selectedTagIds,
            onToggle = { tag ->
                selectedTagIds = if (tag.id in selectedTagIds) selectedTagIds - tag.id else selectedTagIds + tag.id
            },
            onDismiss = { showTagPicker = false },
            maxSelectable = MAX_TAGS_PER_CHAT,
            onCreateTag = onCreateTag?.let { create ->
                { name, color ->
                    create(name, color) { id ->
                        if (selectedTagIds.size < MAX_TAGS_PER_CHAT) selectedTagIds = selectedTagIds + id
                    }
                }
            },
            onManageTags = onManageTags
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (type) {
                    ChatType.CHECKLIST -> "New checklist"
                    ChatType.TABLE -> "New table"
                    else -> "New note"
                },
                fontWeight = FontWeight.Medium
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
//                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    placeholder = { Text("Name…") },
                    shape = RoundedCornerShape(10.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.chatColors.primaryText,
                        unfocusedTextColor = MaterialTheme.chatColors.primaryText,
                        focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                        unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                    ),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconPickerDropdown(
                        selectedEmoji = selectedEmoji,
                        onSelect = { selectedEmoji = it }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    TagsPickerButton(
                        onClick = { showTagPicker = true },
                        buttonColor = MaterialTheme.chatColors.primaryText
                    )
                }

                val selectedTags = tags.filter { it.id in selectedTagIds }
                if (selectedTags.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        selectedTags.forEach { tag -> TagChip(tag) }
                    }
                }

                if (type == ChatType.TABLE) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Columns",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.chatColors.primaryText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (MIN_TABLE_COLUMNS..MAX_TABLE_COLUMNS).forEach { count ->
                            FilterChip(
                                selected = columnCount == count,
                                onClick = { columnCount = count },
                                label = { Text(count.toString()) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    for (index in 0 until columnCount) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = columnNames[index],
                                onValueChange = { columnNames[index] = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("Column ${index + 1}") },
                                shape = RoundedCornerShape(10.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent,
                                    focusedTextColor = MaterialTheme.chatColors.primaryText,
                                    unfocusedTextColor = MaterialTheme.chatColors.primaryText,
                                    focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                                    unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ColumnTypeDropdown(
                                selected = columnTypes[index],
                                onSelect = { columnTypes[index] = it }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            DialogConfirmButton(
                onClick = {
                    selectedEmoji?.let {
                        val columns = if (type == ChatType.TABLE) {
                            List(columnCount) { index ->
                                TableColumnSpec(
                                    name = columnNames[index].trim().ifBlank { "Column ${index + 1}" },
                                    columnType = columnTypes[index]
                                )
                            }
                        } else {
                            emptyList()
                        }
                        onCreate(title, it, selectedTagIds.toList(), columns)
                    }
                },
                enabled = title.isNotBlank() && selectedEmoji != null
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private data class ColumnTypeOption(val type: String, val label: String, val icon: ImageVector)

private val COLUMN_TYPE_OPTIONS = listOf(
    ColumnTypeOption(TableColumnType.TEXT, "Text", Icons.Filled.TextFields),
    ColumnTypeOption(TableColumnType.DATE, "Date", Icons.Filled.CalendarMonth),
    ColumnTypeOption(TableColumnType.STARS, "Stars", Icons.Filled.Star)
)

/** A pill showing the column's value type with a drop-down arrow, opening a menu of the types. */
@Composable
private fun ColumnTypeDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val current = COLUMN_TYPE_OPTIONS.firstOrNull { it.type == selected } ?: COLUMN_TYPE_OPTIONS.first()

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { expanded = true }
                .padding(start = 10.dp, end = 2.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = current.icon,
                contentDescription = null,
                tint = MaterialTheme.chatColors.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = current.label, color = MaterialTheme.chatColors.primaryText)
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = "Column type: ${current.label}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            COLUMN_TYPE_OPTIONS.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, color = MaterialTheme.chatColors.primaryText) },
                    leadingIcon = { Icon(option.icon, contentDescription = null) },
                    onClick = {
                        onSelect(option.type)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun IconPickerDropdown(selectedEmoji: String?, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedEmoji == null) {
                Text(text = "Icon", color = MaterialTheme.chatColors.primaryText)
            } else {
                // Shown like a chat avatar in the list: same circle and icon colours.
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.chatColors.iconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForEmoji(selectedEmoji),
                        contentDescription = null,
                        tint = MaterialTheme.chatColors.avatarIcon,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = "Choose icon",
                tint = if (selectedEmoji == null) MaterialTheme.chatColors.secondaryText else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AppDropdownMenu(
                expanded = expanded, onDismissRequest = { expanded = false },
                modifier = Modifier.padding(2.dp, 2.dp)
            ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CHAT_ICON_OPTIONS.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        row.forEach { option ->
                            IconGridOption(
                                option = option,
                                selected = option.emoji == selectedEmoji,
                                onClick = {
                                    onSelect(option.emoji)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconGridOption(option: ChatIconOption, selected: Boolean, onClick: () -> Unit) {
    // Same colours as the chat avatars in the list; the chosen one gets an accent ring.
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.chatColors.iconBackground)
            .then(if (selected) Modifier.border(2.dp, MaterialTheme.chatColors.primary, CircleShape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = option.icon,
            contentDescription = null,
            tint = MaterialTheme.chatColors.avatarIcon
        )
    }
}
