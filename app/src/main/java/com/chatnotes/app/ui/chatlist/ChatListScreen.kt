package com.chatnotes.app.ui.chatlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.MAX_TAGS_PER_CHAT
import com.chatnotes.app.data.Tag
import com.chatnotes.app.export.ExportFormat
import com.chatnotes.app.ui.components.AppDropdownMenu
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.ExportAction
import com.chatnotes.app.ui.components.ExportBottomSheet
import com.chatnotes.app.ui.components.NewChatDialog
import com.chatnotes.app.ui.components.TagChip
import com.chatnotes.app.ui.components.TagsDropdownButton
import com.chatnotes.app.ui.components.TextInputDialog
import com.chatnotes.app.ui.rememberBackupRestoreLauncher
import com.chatnotes.app.ui.rememberFileExportLauncher
import com.chatnotes.app.ui.rememberMarkdownFolderExportLauncher
import com.chatnotes.app.ui.rememberShareTextLauncher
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
    val tags by viewModel.tags.collectAsState()
    val chatTags by viewModel.chatTags.collectAsState()
    var showNewChatDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    var showExportAllSheet by remember { mutableStateOf(false) }
    var exportTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var tagPickerTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var searchText by remember { mutableStateOf("") }
    var selectedTagIds by remember { mutableStateOf(emptySet<Long>()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.setSearchQuery("")
    }

    val exportLauncher = rememberFileExportLauncher()
    LaunchedEffect(viewModel) {
        viewModel.exportRequests.collect { request -> exportLauncher(request) }
    }
    val exportFolderLauncher = rememberMarkdownFolderExportLauncher()
    LaunchedEffect(viewModel) {
        viewModel.exportFolderRequests.collect { files -> exportFolderLauncher(files) }
    }
    val shareLauncher = rememberShareTextLauncher()
    LaunchedEffect(viewModel) {
        viewModel.shareRequests.collect { content -> shareLauncher(content) }
    }
    val restoreLauncher = rememberBackupRestoreLauncher { json ->
        viewModel.restoreBackup(json) { success, chatsImported ->
            val message = if (success) {
                "Imported $chatsImported chat${if (chatsImported == 1) "" else "s"}"
            } else {
                "Couldn't read that backup file"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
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
                    AppDropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Export all chats", color = MaterialTheme.chatColors.primaryText) },
                            onClick = { topMenuExpanded = false; showExportAllSheet = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Backup", color = MaterialTheme.chatColors.primaryText) },
                            onClick = { topMenuExpanded = false; showBackupSheet = true }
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
                containerColor = MaterialTheme.chatColors.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New chat")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = searchText,
                    onValueChange = { searchText = it; viewModel.setSearchQuery(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search chats…") },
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
                        focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                        unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                    ),
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = ""; viewModel.setSearchQuery("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(4.dp))

                TagsDropdownButton(
                    tags = tags,
                    selectedTagIds = selectedTagIds,
                    icon = Icons.Filled.FilterList,
                    onToggle = { tag ->
                        selectedTagIds = if (tag.id in selectedTagIds) {
                            selectedTagIds - tag.id
                        } else {
                            selectedTagIds + tag.id
                        }
                    }
                )
            }

            if (chatList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (searchText.isBlank()) {
                            "No chats yet.\nTap + to start writing notes to yourself."
                        } else {
                            "No chats match \"$searchText\"."
                        },
                        color = MaterialTheme.chatColors.secondaryText
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    items(chatList, key = { it.id }) { item ->
                        ChatRow(
                            item = item,
                            tags = chatTags[item.id] ?: emptyList(),
                            onClick = { onOpenChat(item.id) },
                            onTogglePin = { viewModel.togglePinned(item) },
                            onRename = { renameTarget = item },
                            onExport = { exportTarget = item },
                            onManageTags = { tagPickerTarget = item },
                            onDelete = { viewModel.deleteChat(item) }
                        )
                    }
                }
            }
        }
    }

    if (showExportAllSheet) {
        ExportBottomSheet(
            title = "Export & share",
            subtitle = "All notes",
            actions = listOf(
                ExportAction(
                    icon = Icons.Filled.Description,
                    title = "Export as MD",
                    subtitle = "One Markdown file per note",
                    onClick = { viewModel.exportAllChats(ExportFormat.MARKDOWN) }
                ),
                ExportAction(
                    icon = Icons.Filled.TextSnippet,
                    title = "Export as TXT",
                    subtitle = "One plain text file per note",
                    onClick = { viewModel.exportAllChats(ExportFormat.PLAIN_TEXT) }
                )
            ),
            onDismiss = { showExportAllSheet = false }
        )
    }

    exportTarget?.let { item ->
        ExportBottomSheet(
            title = "Export & share",
            subtitle = item.title,
            actions = listOf(
                ExportAction(
                    icon = Icons.Filled.Description,
                    title = "Export as MD",
                    subtitle = "Markdown document",
                    onClick = { viewModel.exportChat(item.id, ExportFormat.MARKDOWN) }
                ),
                ExportAction(
                    icon = Icons.Filled.TextSnippet,
                    title = "Export as TXT",
                    subtitle = "Plain text file",
                    onClick = { viewModel.exportChat(item.id, ExportFormat.PLAIN_TEXT) }
                ),
                ExportAction(
                    icon = Icons.Filled.Share,
                    title = "Share raw text",
                    subtitle = "Send the markdown source",
                    onClick = { viewModel.shareChatAsText(item.id) }
                )
            ),
            onDismiss = { exportTarget = null }
        )
    }

    if (showBackupSheet) {
        ExportBottomSheet(
            title = "Backup Notes",
            subtitle = "All notes, in one file",
            actions = listOf(
                ExportAction(
                    icon = Icons.Filled.Backup,
                    title = "Backup now",
                    subtitle = "Save a JSON backup file",
                    onClick = { viewModel.backupNow() }
                ),
                ExportAction(
                    icon = Icons.Filled.Restore,
                    title = "Import from Backup",
                    subtitle = "Add notes from a backup file",
                    onClick = { restoreLauncher() }
                )
            ),
            onDismiss = { showBackupSheet = false }
        )
    }

    if (showNewChatDialog) {
        NewChatDialog(
            tags = tags,
            onDismiss = { showNewChatDialog = false },
            onCreate = { title, emoji, tagIds ->
                showNewChatDialog = false
                viewModel.createChat(title, emoji) { chatId ->
                    if (tagIds.isNotEmpty()) viewModel.setChatTags(chatId, tagIds)
                    onOpenChat(chatId)
                }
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

    tagPickerTarget?.let { item ->
        var selection by remember(item.id) {
            mutableStateOf((chatTags[item.id] ?: emptyList()).map { it.id }.toSet())
        }
        AlertDialog(
            onDismissRequest = { tagPickerTarget = null },
            title = { Text("Tags", color = MaterialTheme.chatColors.primaryText) },
            text = {
                Column {
                    tags.forEach { tag ->
                        val checked = tag.id in selection
                        val enabled = checked || selection.size < MAX_TAGS_PER_CHAT
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = enabled) {
                                    selection = if (checked) selection - tag.id else selection + tag.id
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(color = Color(tag.color), shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tag.name,
                                color = if (enabled) {
                                    MaterialTheme.chatColors.primaryText
                                } else {
                                    MaterialTheme.chatColors.secondaryText
                                }
                            )
                        }
                    }
                    Text(
                        text = "Up to $MAX_TAGS_PER_CHAT tags",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.chatColors.secondaryText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setChatTags(item.id, selection.toList())
                    tagPickerTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { tagPickerTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRow(
    item: ChatListItem,
    tags: List<Tag>,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onExport: () -> Unit,
    onManageTags: () -> Unit,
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
                if (tags.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tags.forEach { tag -> TagChip(tag) }
                    }
                }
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
                val timestamp = item.lastActivityAt ?: item.createdAt
                Text(
                    text = DateTimeUtils.formatListTimestamp(timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.chatColors.secondaryText
                )
            }
        }

        AppDropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(if (item.pinned) "Unpin" else "Pin", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onTogglePin() }
            )
            DropdownMenuItem(text = { Text("Rename", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onRename() })
            DropdownMenuItem(text = { Text("Tags", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onManageTags() })
            DropdownMenuItem(text = { Text("Export", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onExport() })
            DropdownMenuItem(text = { Text("Delete", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onDelete() })
        }
    }
}
