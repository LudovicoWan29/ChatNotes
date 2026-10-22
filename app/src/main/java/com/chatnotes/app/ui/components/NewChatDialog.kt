package com.chatnotes.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.MAX_TAGS_PER_CHAT
import com.chatnotes.app.data.Tag
import com.chatnotes.app.ui.theme.chatColors

@Composable
fun NewChatDialog(
    tags: List<Tag>,
    onDismiss: () -> Unit,
    onCreate: (title: String, emoji: String, tagIds: List<Long>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf<String?>(null) }
    var selectedTagIds by remember { mutableStateOf(emptySet<Long>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New note", fontWeight = FontWeight.Medium) },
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

                    TagsDropdownButton(
                        tags = tags,
                        selectedTagIds = selectedTagIds,
                        onToggle = { tag ->
                            selectedTagIds = if (tag.id in selectedTagIds) {
                                selectedTagIds - tag.id
                            } else {
                                selectedTagIds + tag.id
                            }
                        },
                        maxSelectable = MAX_TAGS_PER_CHAT,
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedEmoji?.let { onCreate(title, it, selectedTagIds.toList()) } },
                enabled = title.isNotBlank() && selectedEmoji != null
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
                Icon(
                    imageVector = iconForEmoji(selectedEmoji),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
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
    val background = if (selected) MaterialTheme.chatColors.bubbleOutgoing else MaterialTheme.chatColors.iconBackground
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = option.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
