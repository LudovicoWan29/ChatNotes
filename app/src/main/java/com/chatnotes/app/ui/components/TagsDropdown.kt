package com.chatnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.Tag
import com.chatnotes.app.ui.theme.chatColors

private const val MAX_TAG_NAME = 24

/** A pill button ("Tags ▾", or an icon + ▾) that opens the tag picker through [onClick]. */
@Composable
fun TagsPickerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Tags",
    icon: ImageVector? = null,
    buttonColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = label, tint = buttonColor)
        } else {
            Text(text = label, color = buttonColor)
        }
        Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = "$label picker", tint = buttonColor)
    }
}

/**
 * Tag picker: the chosen tags on top as chips with a close icon, a search bar
 * (typing a new name offers a "+" to create it) and the remaining tags as chips. Tapping a chip
 * applies immediately.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagPickerDialog(
    title: String,
    tags: List<Tag>,
    selectedTagIds: Set<Long>,
    onToggle: (Tag) -> Unit,
    onDismiss: () -> Unit,
    maxSelectable: Int = Int.MAX_VALUE,
    onCreateTag: ((name: String, color: Int) -> Unit)? = null,
    onManageTags: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null
) {
    var query by remember { mutableStateOf("") }
    var creatingName by remember { mutableStateOf<String?>(null) }
    val trimmed = query.trim()
    val selected = tags.filter { it.id in selectedTagIds }
    val others = tags.filter { it.id !in selectedTagIds && it.name.contains(trimmed, ignoreCase = true) }
    val canSelectMore = selectedTagIds.size < maxSelectable
    val showAdd = onCreateTag != null && trimmed.isNotEmpty() &&
        tags.none { it.name.equals(trimmed, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Medium) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (selected.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        selected.forEach { tag ->
                            PickerTagChip(tag, onClick = { onToggle(tag) }, removable = true)
                        }
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(MAX_TAG_NAME) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search or add tags…") },
                    shape = RoundedCornerShape(28.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.chatColors.primary) },
                    trailingIcon = if (showAdd) {
                        {
                            IconButton(onClick = { creatingName = trimmed }) {
                                Icon(Icons.Filled.Add, contentDescription = "Add tag")
                            }
                        }
                    } else null,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.chatColors.primaryText,
                        unfocusedTextColor = MaterialTheme.chatColors.primaryText,
                        focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                        unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    others.forEach { tag ->
                        PickerTagChip(tag, enabled = canSelectMore, onClick = { onToggle(tag) })
                    }
                }
                if (others.isEmpty() && !showAdd) {
                    Text(
                        text = if (tags.isEmpty()) "No tags yet" else "No results",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.chatColors.secondaryText
                    )
                }
                if (maxSelectable != Int.MAX_VALUE) {
                    Text(
                        text = "Up to $maxSelectable tags",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.chatColors.secondaryText,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = { DialogConfirmButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            Row {
                if (onClear != null) {
                    TextButton(enabled = selectedTagIds.isNotEmpty(), onClick = onClear) { Text("Clear") }
                }
                if (onManageTags != null) {
                    TextButton(onClick = onManageTags) { Text("Manage tags") }
                }
            }
        }
    )

    creatingName?.let { name ->
        EditTagDialog(
            tag = null,
            existing = tags,
            initialName = name,
            onSave = { n, c -> onCreateTag?.invoke(n, c); creatingName = null; query = "" },
            onDelete = null,
            onDismiss = { creatingName = null }
        )
    }
}

/** Tag chip: colored 1.5dp border, light tinted fill, plain text, optional close icon. */
@Composable
fun PickerTagChip(tag: Tag, onClick: () -> Unit, enabled: Boolean = true, removable: Boolean = false) {
    val color = Color(tag.color)
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(color.copy(alpha = 0.12f), shape)
            .border(1.5.dp, color, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = tag.name,
            color = MaterialTheme.chatColors.primaryText,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1
        )
        if (removable) {
            Spacer(modifier = Modifier.padding(start = 4.dp))
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove ${tag.name}",
                tint = MaterialTheme.chatColors.primaryText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Name + color editor for one tag; with an existing tag it also offers delete (after confirmation). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditTagDialog(
    tag: Tag?,
    existing: List<Tag>,
    onSave: (name: String, color: Int) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
    initialName: String = ""
) {
    var name by remember { mutableStateOf(tag?.name ?: initialName) }
    var color by remember { mutableStateOf(tag?.color ?: TAG_COLOR_PALETTE[5]) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    val trimmed = name.trim()
    val duplicate = existing.any { it.id != tag?.id && it.name.equals(trimmed, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (tag == null) "New tag" else "Edit tag",
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (onDelete != null) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete tag")
                    }
                }
            }
        },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(color), CircleShape)
                            .clickable { showColorPicker = true }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(MAX_TAG_NAME) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Name…") },
                        isError = duplicate,
                        supportingText = if (duplicate) { { Text("A tag with this name exists") } } else null,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                    )
                }
            }
        },
        confirmButton = {
            DialogConfirmButton(enabled = trimmed.isNotEmpty() && !duplicate, onClick = { onSave(trimmed, color) }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = color,
            onPick = { color = it; showColorPicker = false },
            onDismiss = { showColorPicker = false }
        )
    }

    if (confirmDelete && tag != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete tag?") },
            text = { Text("\"${tag.name}\" will be removed from all chats.") },
            confirmButton = { DialogConfirmButton(onClick = onDelete) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

/** A colored pill chip for a tag, shown on chat rows. */
@Composable
fun TagChip(tag: Tag, modifier: Modifier = Modifier) {
    val color = Color(tag.color)
    Box(
        modifier = modifier
            .background(color = color.copy(alpha = 0.20f), shape = RoundedCornerShape(50))
            .border(width = 1.dp, color = color, shape = RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 1.dp)
    ) {
        Text(text = tag.name, color = color, style = MaterialTheme.typography.labelSmall)
    }
}
