package com.chatnotes.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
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
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onOpenThread: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val maxBubbleWidth = LocalConfiguration.current.screenWidthDp.dp * 0.8f

    val replyAction = SwipeAction(
        icon = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowForward),
        background = MaterialTheme.chatColors.bubbleIncoming,
        onSwipe = onOpenThread
    )

    SwipeableActionsBox(
        startActions = listOf(replyAction),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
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
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.chatColors.primaryText
                    )
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        if (message.editedAt != null) {
//                            Text(
//                                text = "edited ",
//                                style = MaterialTheme.typography.labelSmall,
//                                color = MaterialTheme.chatColors.secondaryText
//                            )
//                        }
//                        Text(
//                            text = DateTimeUtils.formatTime(message.createdAt),
//                            style = MaterialTheme.typography.labelSmall,
//                            color = MaterialTheme.chatColors.secondaryText,
//                            textAlign = TextAlign.End
//                        )
//                    }
                }

                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Reply in thread", color = MaterialTheme.chatColors.primaryText) },
                        onClick = { menuExpanded = false; onOpenThread() })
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
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open thread",
                        tint = MaterialTheme.chatColors.secondaryText
                    )
                }
            }
        } // Row
    } // SwipeableActionsBox
} // end function
