package com.chatnotes.app.ui.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.Message
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.DateSeparator
import com.chatnotes.app.ui.components.MessageBubble
import com.chatnotes.app.ui.theme.ChatNotesTheme
import com.chatnotes.app.ui.theme.chatColors

/**
 * Static mockup for tuning theme colors visually in Android Studio's Preview pane,
 * without needing a ViewModel/database. Not wired into the app's navigation.
 */
private val previewMessages = listOf(
    Message(id = 1, chatId = 1, text = "Remember to buy milk", createdAt = System.currentTimeMillis() - 7_200_000),
    Message(
        id = 2,
        chatId = 1,
        text = "And check the oil in the car",
        createdAt = System.currentTimeMillis() - 3_600_000,
        editedAt = System.currentTimeMillis() - 1_800_000
    ),
    Message(
        id = 3,
        chatId = 1,
        text = "Idea: weekend trip to the lake?\nMaybe bring the kayak too.",
        createdAt = System.currentTimeMillis()
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatScreenMockup() {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChatAvatar(emoji = "📝", colorSeed = 0, size = 36.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Shopping list", fontWeight = FontWeight.Medium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    Box {
                        IconButton(onClick = {}) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(expanded = true, onDismissRequest = {}) {
                            DropdownMenuItem(text = { Text("Rename", color = MaterialTheme.chatColors.primaryText) }, onClick = {})
                            DropdownMenuItem(text = { Text("Export as Markdown", color = MaterialTheme.chatColors.primaryText) }, onClick = {})
                            DropdownMenuItem(text = { Text("Clear messages", color = MaterialTheme.chatColors.primaryText) }, onClick = {})
                            DropdownMenuItem(text = { Text("Delete chat", color = MaterialTheme.chatColors.primaryText) }, onClick = {})
                        }
                    }
                }
            )
        },
        bottomBar = {
            TextField(
                value = "",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                placeholder = { Text("Write a note…") },
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.chatColors.primaryText,
                    unfocusedTextColor = MaterialTheme.chatColors.primaryText,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface
                ),
                trailingIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = MaterialTheme.chatColors.bubbleOutgoing
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            DateSeparator(label = "Today")
            previewMessages.forEach { message ->
                MessageBubble(
                    message = message,
                    hasThread = message.id == 2L,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    onEdit = {},
                    onDelete = {},
                    onCopy = {},
                    onOpenThread = {}
                )
            }
        }
    }
}

@Preview(name = "Dark", showBackground = true)
@Composable
private fun ChatScreenPreviewDark() {
    ChatNotesTheme(darkTheme = true) {
        ChatScreenMockup()
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
private fun ChatScreenPreviewLight() {
    ChatNotesTheme(darkTheme = false) {
        ChatScreenMockup()
    }
}
