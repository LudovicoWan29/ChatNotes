package com.chatnotes.app.ui.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.Message
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.DateSeparator
import com.chatnotes.app.ui.components.MessageBubble
import com.chatnotes.app.ui.components.TextInputDialog
import com.chatnotes.app.ui.rememberMarkdownExportLauncher
import com.chatnotes.app.ui.theme.chatColors
import com.chatnotes.app.util.DateTimeUtils

private sealed class ChatRowItem {
    data class DateHeader(val label: String) : ChatRowItem()
    data class MessageItem(val message: Message) : ChatRowItem()
}

private fun buildRows(messages: List<Message>): List<ChatRowItem> {
    val rows = mutableListOf<ChatRowItem>()
    var lastDayKey: Long? = null
    for (message in messages) {
        val dayKey = DateTimeUtils.formatDayKey(message.createdAt)
        if (dayKey != lastDayKey) {
            lastDayKey = dayKey
            rows.add(ChatRowItem.DateHeader(DateTimeUtils.formatDateLabel(message.createdAt)))
        }
        rows.add(ChatRowItem.MessageItem(message))
    }
    return rows
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    onChatDeleted: () -> Unit
) {
    val chat by viewModel.chat.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    var inputText by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Message?>(null) }

    val listState = rememberLazyListState()
    val rows = remember(messages) { buildRows(messages) }

    LaunchedEffect(rows.size) {
        if (rows.isNotEmpty()) listState.animateScrollToItem(rows.lastIndex)
    }

    val exportLauncher = rememberMarkdownExportLauncher()
    LaunchedEffect(viewModel) {
        viewModel.exportRequests.collect { request -> exportLauncher(request) }
    }

    val currentChat = chat ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChatAvatar(emoji = currentChat.emoji, colorSeed = currentChat.colorSeed, size = 36.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(currentChat.title, fontWeight = FontWeight.Medium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Rename") }, onClick = { menuExpanded = false; showRenameDialog = true })
                        DropdownMenuItem(
                            text = { Text("Export as Markdown") },
                            onClick = { menuExpanded = false; viewModel.exportChat() }
                        )
                        DropdownMenuItem(text = { Text("Clear messages") }, onClick = { menuExpanded = false; showClearConfirm = true })
                        DropdownMenuItem(text = { Text("Delete chat") }, onClick = { menuExpanded = false; showDeleteConfirm = true })
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding(),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(max = 140.dp),
                        placeholder = { Text("Write a note…") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendMessage(inputText)
                                inputText = ""
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = MaterialTheme.chatColors.topBar
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (rows.isEmpty()) {
                Text(
                    text = "No notes yet. Write your first message below.",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    color = MaterialTheme.chatColors.secondaryText
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    items(rows) { row ->
                        when (row) {
                            is ChatRowItem.DateHeader -> DateSeparator(label = row.label)
                            is ChatRowItem.MessageItem -> MessageBubble(
                                message = row.message,
                                modifier = Modifier.padding(vertical = 2.dp),
                                onEdit = { editTarget = row.message },
                                onDelete = { viewModel.deleteMessage(row.message) },
                                onCopy = { clipboardManager.setText(AnnotatedString(row.message.text)) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        TextInputDialog(
            title = "Rename chat",
            initialValue = currentChat.title,
            confirmLabel = "Rename",
            onDismiss = { showRenameDialog = false },
            onConfirm = { newTitle -> viewModel.renameChat(newTitle); showRenameDialog = false }
        )
    }

    editTarget?.let { message ->
        TextInputDialog(
            title = "Edit message",
            initialValue = message.text,
            confirmLabel = "Save",
            onDismiss = { editTarget = null },
            onConfirm = { newText -> viewModel.editMessage(message, newText); editTarget = null }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear messages?") },
            text = { Text("All notes in this chat will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages(); showClearConfirm = false }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete chat?") },
            text = { Text("\"${currentChat.title}\" and all its notes will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteChatAndNotify(onChatDeleted)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
