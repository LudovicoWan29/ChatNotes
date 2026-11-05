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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.FolderListItem
import com.chatnotes.app.data.MAX_TAGS_PER_CHAT
import com.chatnotes.app.data.Tag
import com.chatnotes.app.export.ExportFormat
import com.chatnotes.app.ui.components.AppDropdownMenu
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.ExportAction
import com.chatnotes.app.ui.components.ExportBottomSheet
import com.chatnotes.app.ui.components.FolderAvatar
import com.chatnotes.app.ui.components.NewFolderDialog
import com.chatnotes.app.ui.components.NewChatDialog
import com.chatnotes.app.ui.components.TagChip
import com.chatnotes.app.ui.components.TagsDropdownButton
import com.chatnotes.app.ui.components.TextInputDialog
import com.chatnotes.app.ui.rememberBackupRestoreLauncher
import com.chatnotes.app.ui.rememberChatImportLauncher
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
    onOpenFolder: (Long) -> Unit = {},
    onOpenAbout: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    archived: Boolean = false,
    onBack: () -> Unit = {},
    onOpenArchived: (String?) -> Unit = {}
) {
    val chatList by viewModel.chatList.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val showFolders by viewModel.showFolders.collectAsState()
    val currentFolder by viewModel.currentFolder.collectAsState()
    val allFolders by viewModel.allFolders.collectAsState()
    val archivedCount by viewModel.archivedCount.collectAsState()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val chatTags by viewModel.chatTags.collectAsState()
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var renameFolderTarget by remember { mutableStateOf<Pair<Long, String>?>(null) }
    var deleteFolderTarget by remember { mutableStateOf<Pair<Long, String>?>(null) }
    var moveTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var renameTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    var showExportAllSheet by remember { mutableStateOf(false) }
    var exportTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var tagPickerTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var deleteTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var searchText by remember { mutableStateOf("") }
    var selectedTagIds by remember { mutableStateOf(emptySet<Long>()) }
    // With tags selected, only chats carrying at least one of them are listed.
    val visibleChats = remember(chatList, chatTags, selectedTagIds) {
        if (selectedTagIds.isEmpty()) {
            chatList
        } else {
            chatList.filter { chat -> chatTags[chat.id].orEmpty().any { it.id in selectedTagIds } }
        }
    }
    var newChatMenuExpanded by remember { mutableStateOf(false) }
    var pendingNewChatType by remember { mutableStateOf(ChatType.NOTE) }
    val context = LocalContext.current
    val inFolder = viewModel.folderId != null
    val isHome = !archived && !inFolder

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
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    val restoreLauncher = rememberBackupRestoreLauncher { json -> pendingRestoreJson = json }

    fun showImportResult(success: Boolean, imported: Int, skipped: Int, failureMessage: String) {
        val message = when {
            !success -> failureMessage
            skipped > 0 -> "Imported $imported chat${if (imported == 1) "" else "s"}, skipped $skipped duplicate${if (skipped == 1) "" else "s"}"
            else -> "Imported $imported chat${if (imported == 1) "" else "s"}"
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun runRestore(json: String, wipeExisting: Boolean) {
        viewModel.restoreBackup(json, wipeExisting) { success, imported, skipped ->
            showImportResult(success, imported, skipped, "Couldn't read that backup file")
        }
    }

    val importChatLauncher = rememberChatImportLauncher { content ->
        viewModel.importChatFile(content) { success, imported, skipped ->
            showImportResult(success, imported, skipped, "Couldn't read that file")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            inFolder -> currentFolder?.title ?: ""
                            !archived -> "Chat Notes"
                            selectedTypeFilter == ChatType.NOTE -> "Archived Notes"
                            selectedTypeFilter == ChatType.CHECKLIST -> "Archived Checklists"
                            selectedTypeFilter == ChatType.TABLE -> "Archived Tables"
                            else -> "Archived"
                        },
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    if (!isHome) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    if (inFolder) {
                        IconButton(onClick = { topMenuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Folder options")
                        }
                        AppDropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Rename folder", color = MaterialTheme.chatColors.primaryText) },
                                onClick = {
                                    topMenuExpanded = false
                                    currentFolder?.let { renameFolderTarget = it.id to it.title }
                                }
                            )
                            currentFolder?.let { folder ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (folder.showInMainLists) "Hide notes from main lists" else "Show notes in main lists",
                                            color = MaterialTheme.chatColors.primaryText
                                        )
                                    },
                                    onClick = {
                                        topMenuExpanded = false
                                        viewModel.setFolderShowInMainLists(folder.id, !folder.showInMainLists)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Export folder", color = MaterialTheme.chatColors.primaryText) },
                                onClick = {
                                    topMenuExpanded = false
                                    viewModel.exportFolderAsJson(viewModel.folderId!!)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete folder", color = MaterialTheme.chatColors.primaryText) },
                                onClick = {
                                    topMenuExpanded = false
                                    currentFolder?.let { deleteFolderTarget = it.id to it.title }
                                }
                            )
                        }
                    }
                    if (isHome) {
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
                }
            )
        },
        floatingActionButton = {
            if (!archived) {
                Box {
                    FloatingActionButton(
                        onClick = { if (showFolders) showNewFolderDialog = true else newChatMenuExpanded = true },
                        containerColor = MaterialTheme.chatColors.primary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "New chat")
                    }
                    AppDropdownMenu(expanded = newChatMenuExpanded, onDismissRequest = { newChatMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Note", color = MaterialTheme.chatColors.primaryText) },
                            leadingIcon = { Icon(Icons.Filled.Notes, contentDescription = null) },
                            onClick = {
                                newChatMenuExpanded = false
                                pendingNewChatType = ChatType.NOTE
                                showNewChatDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Checklist", color = MaterialTheme.chatColors.primaryText) },
                            leadingIcon = { Icon(Icons.Filled.CheckBox, contentDescription = null) },
                            onClick = {
                                newChatMenuExpanded = false
                                pendingNewChatType = ChatType.CHECKLIST
                                showNewChatDialog = true
                            }
                        )
                        if (ChatType.TABLES_ENABLED) {
                            DropdownMenuItem(
                                text = { Text("Table", color = MaterialTheme.chatColors.primaryText) },
                                leadingIcon = { Icon(Icons.Filled.TableChart, contentDescription = null) },
                                onClick = {
                                    newChatMenuExpanded = false
                                    pendingNewChatType = ChatType.TABLE
                                    showNewChatDialog = true
                                }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!archived) {
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!inFolder) {
                            IconButton(onClick = { viewModel.setShowFolders(true) }) {
                                Icon(
                                    imageVector = Icons.Filled.Folder,
                                    contentDescription = "Folders",
                                    tint = if (showFolders) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.chatColors.primary
                                    }
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                viewModel.onTypeTabClicked(ChatType.NOTE)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Notes",
                                tint = if (selectedTypeFilter == ChatType.NOTE && !showFolders) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.chatColors.primary
                                }
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.onTypeTabClicked(ChatType.CHECKLIST)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckBox,
                                contentDescription = "Checklists",
                                tint = if (selectedTypeFilter == ChatType.CHECKLIST && !showFolders) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.chatColors.primary
                                }
                            )
                        }
                        if (ChatType.TABLES_ENABLED) {
                            IconButton(
                                onClick = {
                                    viewModel.onTypeTabClicked(ChatType.TABLE)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TableChart,
                                    contentDescription = "Tables",
                                    tint = if (selectedTypeFilter == ChatType.TABLE && !showFolders) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.chatColors.primary
                                    }
                                )
                            }
                        }
                    }
                }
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
                    buttonColor = if (selectedTagIds.isEmpty()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.chatColors.primary
                    },
                    onToggle = { tag ->
                        selectedTagIds = if (tag.id in selectedTagIds) {
                            selectedTagIds - tag.id
                        } else {
                            selectedTagIds + tag.id
                        }
                    }
                )
            }

            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (folders.isNotEmpty()) {
                    items(folders, key = { "folder_${it.id}" }) { folder ->
                        FolderRow(
                            item = folder,
                            onClick = { onOpenFolder(folder.id) },
                            onTogglePin = { viewModel.toggleFolderPinned(folder) },
                            onRename = { renameFolderTarget = folder.id to folder.title },
                            onToggleShowInMainLists = {
                                viewModel.setFolderShowInMainLists(folder.id, !folder.showInMainLists)
                            },
                            onExport = { viewModel.exportFolderAsJson(folder.id) },
                            onDelete = { deleteFolderTarget = folder.id to folder.title }
                        )
                    }
                }

                if (visibleChats.isEmpty() && folders.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillParentMaxWidth().padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    searchText.isNotBlank() -> "No chats match \"$searchText\"."
                                    selectedTagIds.isNotEmpty() -> "No chats with the selected tags."
                                    archived -> "No archived chats."
                                    showFolders -> "No folders yet.\nTap + to create one."
                                    inFolder -> "This folder is empty.\nTap + to add a note."
                                    selectedTypeFilter == ChatType.NOTE -> "No notes yet."
                                    selectedTypeFilter == ChatType.CHECKLIST -> "No checklists yet."
                                    selectedTypeFilter == ChatType.TABLE -> "No tables yet."
                                    else -> "No chats yet.\nTap + to start writing notes to yourself."
                                },
                                color = MaterialTheme.chatColors.secondaryText
                            )
                        }
                    }
                } else {
                    items(visibleChats, key = { it.id }) { item ->
                        ChatRow(
                            item = item,
                            tags = chatTags[item.id] ?: emptyList(),
                            archived = archived,
                            onClick = { onOpenChat(item.id) },
                            onTogglePin = { viewModel.togglePinned(item) },
                            onRename = { renameTarget = item },
                            onExport = { exportTarget = item },
                            onManageTags = { tagPickerTarget = item },
                            onMoveToFolder = { moveTarget = item },
                            onToggleArchive = { viewModel.setArchived(item, !archived) },
                            onDelete = { deleteTarget = item }
                        )
                    }
                }

                if (isHome && !showFolders && archivedCount > 0) {
                    item { ArchivedRow(onClick = { onOpenArchived(selectedTypeFilter) }) }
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
                    icon = Icons.Filled.Backup,
                    title = "Export for Chat Notes",
                    subtitle = "Re-importable, keeps tags and threads",
                    onClick = { viewModel.exportChatAsJson(item.id) }
                ),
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
                ),
                ExportAction(
                    icon = Icons.Filled.Description,
                    title = "Import a chat",
                    subtitle = "Add one note from a JSON or Markdown file",
                    onClick = { importChatLauncher() }
                )
            ),
            onDismiss = { showBackupSheet = false }
        )
    }

    pendingRestoreJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            title = { Text("Restore backup", color = MaterialTheme.chatColors.primaryText) },
            text = {
                Text(
                    "Wipe your current notes and replace them with the backup, " +
                        "or merge it in and skip any chat that already exists with the same name and type?",
                    color = MaterialTheme.chatColors.primaryText
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    runRestore(json, wipeExisting = false)
                    pendingRestoreJson = null
                }) { Text("Merge") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { pendingRestoreJson = null }) { Text("Cancel") }
                    TextButton(onClick = {
                        runRestore(json, wipeExisting = true)
                        pendingRestoreJson = null
                    }) { Text("Wipe & replace") }
                }
            }
        )
    }

    if (showNewChatDialog) {
        NewChatDialog(
            tags = tags,
            type = pendingNewChatType,
            onDismiss = { showNewChatDialog = false },
            onCreate = { title, emoji, tagIds, columns ->
                showNewChatDialog = false
                viewModel.createChat(title, emoji, pendingNewChatType, columns) { chatId ->
                    if (tagIds.isNotEmpty()) viewModel.setChatTags(chatId, tagIds)
                    onOpenChat(chatId)
                }
            }
        )
    }

    if (showNewFolderDialog) {
        NewFolderDialog(
            onDismiss = { showNewFolderDialog = false },
            onCreate = { name, showInMainLists ->
                viewModel.createFolder(name, showInMainLists)
                showNewFolderDialog = false
            }
        )
    }

    renameFolderTarget?.let { (folderId, title) ->
        TextInputDialog(
            title = "Rename folder",
            initialValue = title,
            confirmLabel = "Rename",
            onDismiss = { renameFolderTarget = null },
            onConfirm = { newTitle ->
                viewModel.renameFolder(folderId, newTitle)
                renameFolderTarget = null
            }
        )
    }

    deleteFolderTarget?.let { (folderId, title) ->
        AlertDialog(
            onDismissRequest = { deleteFolderTarget = null },
            title = { Text("Delete folder?") },
            text = { Text("Delete only \"$title\", or the folder and every note inside it?") },
            confirmButton = {
                TextButton(onClick = {
                    deleteFolderTarget = null
                    viewModel.deleteFolder(folderId, deleteNotes = false) { if (inFolder) onBack() }
                }) { Text("Folder only") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { deleteFolderTarget = null }) { Text("Cancel") }
                    TextButton(onClick = {
                        deleteFolderTarget = null
                        viewModel.deleteFolder(folderId, deleteNotes = true) { if (inFolder) onBack() }
                    }) { Text("Folder & notes") }
                }
            }
        )
    }

    moveTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { moveTarget = null },
            title = { Text("Add to folder", color = MaterialTheme.chatColors.primaryText) },
            text = {
                Column {
                    val options = listOf<Pair<Long?, String>>(null to "No folder") +
                        allFolders.map { it.id to it.title }
                    options.forEach { (folderId, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.moveChatToFolder(item.id, folderId)
                                    moveTarget = null
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = item.folderId == folderId, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = name,
                                color = MaterialTheme.chatColors.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (allFolders.isEmpty()) {
                        Text(
                            text = "Create a folder from the + button first.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.chatColors.secondaryText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { moveTarget = null }) { Text("Cancel") } }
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

    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete chat?") },
            text = { Text("\"${item.title}\" and all its notes will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteChat(item)
                    deleteTarget = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRow(
    item: ChatListItem,
    tags: List<Tag>,
    archived: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onExport: () -> Unit,
    onManageTags: () -> Unit,
    onMoveToFolder: () -> Unit,
    onToggleArchive: () -> Unit,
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
            DropdownMenuItem(text = { Text("Add to folder", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onMoveToFolder() })
            DropdownMenuItem(text = { Text("Export", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onExport() })
            DropdownMenuItem(
                text = { Text(if (archived) "Unarchive" else "Archive", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onToggleArchive() }
            )
            DropdownMenuItem(text = { Text("Delete", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onDelete() })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderRow(
    item: FolderListItem,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onToggleShowInMainLists: () -> Unit,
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
            FolderAvatar()
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (item.noteCount == 1) "1 note" else "${item.noteCount} notes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.chatColors.secondaryText,
                    modifier = Modifier.padding(top = 2.dp)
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
                Text(
                    text = DateTimeUtils.formatListTimestamp(item.lastActivityAt ?: item.createdAt),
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
            DropdownMenuItem(
                text = {
                    Text(
                        if (item.showInMainLists) "Hide notes from main lists" else "Show notes in main lists",
                        color = MaterialTheme.chatColors.primaryText
                    )
                },
                onClick = { menuExpanded = false; onToggleShowInMainLists() }
            )
            DropdownMenuItem(text = { Text("Export", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onExport() })
            DropdownMenuItem(text = { Text("Delete", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; onDelete() })
        }
    }
}

@Composable
private fun ArchivedRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Archive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Archived",
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.chatColors.primaryText
        )
    }
}
