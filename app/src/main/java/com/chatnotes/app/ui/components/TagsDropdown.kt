package com.chatnotes.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.Tag
import com.chatnotes.app.ui.theme.chatColors

/** A pill button ("Tags ▾", or an icon + ▾) that opens a checkable, colored-dot multi-select menu. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagsDropdownButton(
    tags: List<Tag>,
    selectedTagIds: Set<Long>,
    onToggle: (Tag) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Tags",
    icon: ImageVector? = null,
    maxSelectable: Int = Int.MAX_VALUE,
    buttonColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = label, tint = buttonColor)
            } else {
                Text(text = label, color = buttonColor)
            }
            Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = "$label dropdown", tint = buttonColor)
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            tags.forEach { tag ->
                val checked = tag.id in selectedTagIds
                val enabled = checked || selectedTagIds.size < maxSelectable
                DropdownMenuItem(
                    enabled = enabled,
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(color = Color(tag.color), shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tag.name,
                                color = MaterialTheme.chatColors.primaryText,
                                modifier = Modifier.weight(1f)
                            )
                            if (checked) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.chatColors.bubbleOutgoing
                                )
                            }
                        }
                    },
                    onClick = { onToggle(tag) }
                )
            }
        }
    }
}

/** A colored pill chip for a tag, GitHub-label style: colored border + text, no fill. */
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
