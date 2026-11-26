package com.chatnotes.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.chatnotes.app.util.linkifiedText
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.chatnotes.app.data.Message
import com.chatnotes.app.ui.theme.chatColors
import com.chatnotes.app.util.DateTimeUtils

import me.saket.swipe.SwipeAction
import me.saket.swipe.SwipeableActionsBox

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: Message,
    bubbleColor: Color = MaterialTheme.chatColors.bubbleOutgoing,
    hasThread: Boolean = false,
    /** Non-null when the thread is nested below the message: the arrow shows whether it is open. */
    threadExpanded: Boolean? = null,
    checklist: Boolean = false,
    onToggleChecked: () -> Unit = {},
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onOpenThread: () -> Unit,
    onMoveToThread: (() -> Unit)? = null,
    /** Adds the message to the selection (or removes it, if already selected). */
    onSelect: () -> Unit = {},
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onSelectToggle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    // Not the theme primary: in dark mode it equals the bubble color and the link would vanish.
    val linkColor = if (MaterialTheme.chatColors.primaryText.luminance() > 0.5f) Color(0xFF8AB4F8) else Color(0xFF0B57D0)
    val linkText = remember(message.text, linkColor) { linkifiedText(message.text, linkColor) }
    val maxBubbleWidth = LocalConfiguration.current.screenWidthDp.dp * 0.8f

    val replyAction = SwipeAction(
        icon = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowForward),
        background = MaterialTheme.chatColors.bubbleIncoming,
        onSwipe = onOpenThread
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) MaterialTheme.chatColors.primary.copy(alpha = 0.22f) else Color.Transparent)
    ) {
    SwipeableActionsBox(
        startActions = if (selectionMode) emptyList() else listOf(replyAction),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = if (checklist) Modifier.weight(1f) else Modifier) {
                if (checklist) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                // Only the checkbox toggles; tapping the text opens the thread, if there is one.
                                onClick = { if (hasThread) onOpenThread() },
                                onLongClick = { menuExpanded = true }
                            )
                            .padding(horizontal = 4.dp, vertical = 0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 32.dp) {
                            Checkbox(checked = message.checked, onCheckedChange = { onToggleChecked() })
                        }
                        LinkText(
                            text = linkText,
                            style = MaterialTheme.typography.bodyLarge,
                            onClick = { if (hasThread) onOpenThread() },
                            onLongClick = { menuExpanded = true },
                            color = if (message.checked) {
                                MaterialTheme.chatColors.secondaryText
                            } else {
                                MaterialTheme.chatColors.primaryText
                            },
                            textDecoration = if (message.checked) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(max = maxBubbleWidth)
                            .background(bubbleColor, RoundedCornerShape(12.dp, 2.dp, 12.dp, 12.dp))
                            .combinedClickable(
                                onClick = {},
                                onLongClick = { menuExpanded = true }
                            )
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        LinkText(
                            text = linkText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.chatColors.primaryText,
                            onLongClick = { menuExpanded = true }
                        )
                    }
                }

                AppDropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = {
                            Text(if (selected) "Deselect" else "Select", color = MaterialTheme.chatColors.primaryText)
                        },
                        onClick = { menuExpanded = false; onSelect() })
                    DropdownMenuItem(
                        text = { Text("Reply in thread", color = MaterialTheme.chatColors.primaryText) },
                        onClick = { menuExpanded = false; onOpenThread() })
                    if (onMoveToThread != null) {
                        DropdownMenuItem(
                            text = { Text("Move into a thread…", color = MaterialTheme.chatColors.primaryText) },
                            onClick = { menuExpanded = false; onMoveToThread() })
                    }
                    DropdownMenuItem(
                        text = { Text("Copy", color = MaterialTheme.chatColors.primaryText) },
                        onClick = { menuExpanded = false; onCopy() })
                    DropdownMenuItem(
                        text = { Text("Edit", color = MaterialTheme.chatColors.primaryText) },
                        onClick = { menuExpanded = false; onEdit() })
                    DropdownMenuItem(
                        text = { Text("Delete", color = MaterialTheme.chatColors.primaryText) },
                        onClick = { menuExpanded = false; onDelete() })
                }
            } // Box
            if (hasThread) {
                Spacer(modifier = Modifier.width(3.dp))
                IconButton(onClick = onOpenThread, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = when (threadExpanded) {
                            null -> Icons.AutoMirrored.Filled.ArrowForward
                            true -> Icons.Filled.KeyboardArrowDown
                            false -> Icons.AutoMirrored.Filled.KeyboardArrowRight
                        },
                        contentDescription = if (threadExpanded == null) "Open thread" else "Show or hide thread",
                        tint = MaterialTheme.chatColors.secondaryText
                    )
                }
            }
        } // Row
    } // SwipeableActionsBox
    if (selectionMode) {
        // Sits on top so every tap (checkbox included) toggles the selection; long-press still opens the menu.
        Box(
            modifier = Modifier
                .matchParentSize()
                .combinedClickable(onClick = onSelectToggle, onLongClick = { menuExpanded = true })
        )
    }
    } // selection highlight Box
} // end function
