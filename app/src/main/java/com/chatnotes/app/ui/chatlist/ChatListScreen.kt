package com.chatnotes.app.ui.chatlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.NewChatDialog
import com.chatnotes.app.ui.components.TextInputDialog
import com.chatnotes.app.ui.rememberMarkdownExportLauncher
import com.chatnotes.app.ui.rememberMarkdownFolderExportLauncher
import com.chatnotes.app.ui.theme.chatColors
import com.chatnotes.app.util.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatListScreen(
    viewModel: ChatListViewModel,
    onOpenChat: (Long) -> Unit,
    onOpenAbout: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val chatList by viewModel.chatList.collectAsState()
    val categories by viewModel.categories.collectAsState()
    var showNewChatDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var topMenuExpanded by remember { mutableStateOf(false) }

    val exportLauncher = rememberMarkdownExportLauncher()
    LaunchedEffect(viewModel) {
        viewModel.exportRequests.collect { request -> exportLauncher(request) }
    }
    val exportFolderLauncher = rememberMarkdownFolderExportLauncher()
    LaunchedEffect(viewModel) {
        viewModel.exportFolderRequests.collect { files -> exportFolderLauncher(files) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat Notes", fontWeight = FontWeight.Medium) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.WbSunny,
                            contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme"
                        )
                    }
                    IconButton(onClick = { topMenuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Export all chats as Markdown", color = MaterialTheme.chatColors.primaryText) },
                            onClick = { topMenuExpanded = false; viewModel.exportAllChats() }
                        )
                        DropdownMenuItem(
                            text = { Text("About", color = MaterialTheme.chatColors.primaryText) },
                            onClick = { topMenuExpanded = false; onOpenAbout() }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewChatDialog = true },
                containerColor = MaterialTheme.chatColors.bubbleOutgoing,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New chat")
            }
        }
    ) { padding ->
        if (chatList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    text = "No chats yet.\nTap + to start writing notes to yourself.",
                    color = MaterialTheme.chatColors.secondaryText
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(chatList, key = { it.id }) { item ->
                    ChatRow(
                        item = item,
                        onClick = { onOpenChat(item.id) },
                        onTogglePin = { viewModel.togglePinned(item) },
                        onRename = { renameTarget = item },
                        onExport = { viewModel.exportChat(item.id) },
                        onDelete = { viewModel.deleteChat(item) }
                    )
                }
            }
        }
    }

    if (showNewChatDialog) {
        NewChatDialog(
            categories = categories,
            onAddCategory = { name, emoji, onCreated -> viewModel.addCategory(name, emoji, onCreated) },
            onDeleteCategory = { category -> viewModel.deleteCategory(category) },
            onDismiss = { showNewChatDialog = false },
            onCreate = { title, emoji ->
                showNewChatDialog = false
                viewModel.createChat(title, emoji) { chatId -> onOpenChat(chatId) }
            }
        )
    }

    renameTarget?.let { item ->
        TextInputDialog(
            title = "Rename note",
            initialValue = item.title,
            confirmLabel = "Rename",
            onDismiss = { renameTarget = null },
            onConfirm = { newTitle ->
                viewModel.renameChat(item.id, newTitle)
                renameTarget = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRow(
    item: ChatListItem,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = { menuExpanded = true })
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChatAvatar(emoji = item.emoji, colorSeed = item.colorSeed)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.lastMessageText?.replace("\n", " ") ?: "No messages yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.chatColors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (item.pinned) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = "Pinned",
                        tint = MaterialTheme.chatColors.secondaryText,
                        modifier = Modifier.width(16.dp)
                    )
                }
                val timestamp = item.lastMessageAt ?: item.createdAt
                Text(
                    text = DateTimeUtils.formatListTimestamp(timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.chatColors.secondaryText
                )
            }
        }

        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(if (item.pinned) "Unpin" else "Pin", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onTogglePin() }
            )
            DropdownMenuItem(text = { Text("Rename", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onRename() })
            DropdownMenuItem(text = { Text("Export as Markdown", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onExport() })
            DropdownMenuItem(text = { Text("Delete", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onDelete() })
        }
    }
}
