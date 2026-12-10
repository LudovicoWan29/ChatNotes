package com.chatnotes.app.ui.chatlist

import androidx.compose.foundation.ExperimentalFoundationApi
import com.chatnotes.app.ui.components.DialogConfirmButton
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Edit
import com.chatnotes.app.ui.components.ActionBottomSheet
import com.chatnotes.app.ui.components.SheetAction
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withTimeoutOrNull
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
import com.chatnotes.app.ui.components.TagPickerDialog
import com.chatnotes.app.ui.components.TagsPickerButton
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
    onOpenManageTags: () -> Unit = {},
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
    var showFilterPicker by remember { mutableStateOf(false) }
    var tagPickerTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var deleteTarget by remember { mutableStateOf<ChatListItem?>(null) }
    var searchText by remember { mutableStateOf("") }
    var selectedTagIds by remember { mutableStateOf(emptySet<Long>()) }
    // Tags deleted elsewhere (Manage tags page) must not stay in the filter.
    LaunchedEffect(tags) {
        val existing = tags.map { it.id }.toSet()
        if (!existing.containsAll(selectedTagIds)) selectedTagIds = selectedTagIds intersect existing
    }
    // With tags selected, only chats carrying at least one of them are listed.
    val visibleChats = remember(chatList, chatTags, selectedTagIds) {
        if (selectedTagIds.isEmpty()) {
            chatList
        } else {
            chatList.filter { chat -> chatTags[chat.id].orEmpty().any { it.id in selectedTagIds } }
        }
    }
    val listState = rememberLazyListState()
    // A chat was just created: show the list from the top once it is back on screen.
    LaunchedEffect(visibleChats.isNotEmpty()) {
        if (visibleChats.isNotEmpty() && viewModel.consumeScrollToTop()) listState.scrollToItem(0)
    }
    var isSelectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var showExportSelectedSheet by remember { mutableStateOf(false) }
    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }
    var showDeleteSelectedFoldersConfirm by remember { mutableStateOf(false) }
    fun exitSelectMode() {
        isSelectMode = false
        selectedIds = emptySet()
    }
    fun toggleSelected(id: Long) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }
    // Chats that leave the list (other tab, filter, deleted) leave the selection too.
    LaunchedEffect(visibleChats) {
        if (!showFolders) {
            val visible = visibleChats.map { it.id }.toSet()
            if (!visible.containsAll(selectedIds)) selectedIds = selectedIds intersect visible
        }
    }
    // Folders deleted while selected leave the selection too.
    LaunchedEffect(folders) {
        if (showFolders) {
            val existing = folders.map { it.id }.toSet()
            if (!existing.containsAll(selectedIds)) selectedIds = selectedIds intersect existing
        }
    }
    // The selection is of chats or of folders, never both: switching tab ends it.
    LaunchedEffect(showFolders) { exitSelectMode() }
    BackHandler(enabled = isSelectMode) { exitSelectMode() }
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

    val snackbarHostState = remember { SnackbarHostState() }
    // Archive / delete: "Undo" stays for five seconds. A newer operation replaces the older snackbar.
    LaunchedEffect(viewModel) {
        viewModel.undoEvents.collectLatest { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = withTimeoutOrNull(UNDO_WINDOW_MS) {
                snackbarHostState.showSnackbar(
                    message = event.message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Indefinite
                )
            }
            if (result == SnackbarResult.ActionPerformed) event.onUndo()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            isSelectMode -> "${selectedIds.size} selected"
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
                    if (isSelectMode) {
                        IconButton(onClick = { exitSelectMode() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel selection")
                        }
                    } else if (!isHome) {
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
                    val selectItem: @Composable () -> Unit = {
                        DropdownMenuItem(
                            text = { Text("Select", color = MaterialTheme.chatColors.primaryText) },
                            enabled = if (showFolders) folders.isNotEmpty() else visibleChats.isNotEmpty(),
                            onClick = { topMenuExpanded = false; selectedIds = emptySet(); isSelectMode = true }
                        )
                    }
                    if (isSelectMode && showFolders) {
                        IconButton(
                            enabled = selectedIds.size < folders.size,
                            onClick = { selectedIds = folders.map { it.id }.toSet() }
                        ) { Icon(Icons.Filled.SelectAll, contentDescription = "Select all") }
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = { showDeleteSelectedFoldersConfirm = true }
                        ) { Icon(Icons.Filled.Delete, contentDescription = "Delete selected") }
                    } else if (isSelectMode) {
                        IconButton(
                            enabled = selectedIds.size < visibleChats.size,
                            onClick = { selectedIds = visibleChats.map { it.id }.toSet() }
                        ) { Icon(Icons.Filled.SelectAll, contentDescription = "Select all") }
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = {
                                viewModel.archiveWithUndo(selectedIds.toList(), archived = !archived)
                                exitSelectMode()
                            }
                        ) {
                            Icon(
                                if (archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                                contentDescription = if (archived) "Unarchive selected" else "Archive selected"
                            )
                        }
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = { showExportSelectedSheet = true }
                        ) { Icon(Icons.Filled.Share, contentDescription = "Export selected") }
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = { showDeleteSelectedConfirm = true }
                        ) { Icon(Icons.Filled.Delete, contentDescription = "Delete selected") }
                    } else if (archived) {
                        IconButton(onClick = { topMenuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                        }
                        AppDropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                            selectItem()
                        }
                    } else if (inFolder) {
                        IconButton(onClick = { topMenuExpanded = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Folder options")
                        }
                        AppDropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                            selectItem()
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
                    if (isHome && !isSelectMode) {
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
                            selectItem()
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
            if (!archived && !isSelectMode) {
                Box {
                    FloatingActionButton(
                        onClick = { if (showFolders) showNewFolderDialog = true else newChatMenuExpanded = true },
                        containerColor = MaterialTheme.chatColors.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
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
                            BottomTabButton(
                                icon = Icons.Filled.Folder,
                                description = "Folders",
                                selected = showFolders,
                                onClick = { viewModel.setShowFolders(true) }
                            )
                        }
                        BottomTabButton(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            description = "Notes",
                            selected = selectedTypeFilter == ChatType.NOTE && !showFolders,
                            onClick = { viewModel.onTypeTabClicked(ChatType.NOTE) }
                        )
                        BottomTabButton(
                            icon = Icons.Filled.CheckBox,
                            description = "Checklists",
                            selected = selectedTypeFilter == ChatType.CHECKLIST && !showFolders,
                            onClick = { viewModel.onTypeTabClicked(ChatType.CHECKLIST) }
                        )
                        BottomTabButton(
                            icon = Icons.Filled.TableChart,
                            description = "Tables",
                            selected = selectedTypeFilter == ChatType.TABLE && !showFolders,
                            onClick = { viewModel.onTypeTabClicked(ChatType.TABLE) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (!isSelectMode) {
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
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.chatColors.primary) },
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

                    TagsPickerButton(
                        onClick = { showFilterPicker = true },
                        icon = Icons.Filled.FilterList,
                        buttonColor = if (selectedTagIds.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.chatColors.primary
                        }
                    )
                }
            }

            LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (folders.isNotEmpty()) {
                    items(folders, key = { "folder_${it.id}" }) { folder ->
                        FolderRow(
                            item = folder,
                            selectionMode = isSelectMode,
                            selected = folder.id in selectedIds,
                            onSelectToggle = { toggleSelected(folder.id) },
                            onSelect = { isSelectMode = true; selectedIds = setOf(folder.id) },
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
                            selectionMode = isSelectMode,
                            selected = item.id in selectedIds,
                            onSelectToggle = { toggleSelected(item.id) },
                            onSelect = { isSelectMode = true; selectedIds = setOf(item.id) },
                            onClick = { onOpenChat(item.id) },
                            onTogglePin = { viewModel.togglePinned(item) },
                            onRename = { renameTarget = item },
                            onExport = { exportTarget = item },
                            onManageTags = { tagPickerTarget = item },
                            onMoveToFolder = { moveTarget = item },
                            onToggleArchive = { viewModel.archiveWithUndo(listOf(item.id), !archived) },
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
                DialogConfirmButton(onClick = {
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
            onCreateTag = { name, color, onCreated -> viewModel.addTag(name, color, onCreated) },
            onManageTags = { showFilterPicker = false; tagPickerTarget = null; showNewChatDialog = false; onOpenManageTags() },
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
                DialogConfirmButton(onClick = {
                    deleteFolderTarget = null
                    if (inFolder) viewModel.deleteFolder(folderId, deleteNotes = false) { onBack() }
                    else viewModel.deleteFoldersWithUndo(listOf(folderId), deleteNotes = false)
                }) { Text("Folder only") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { deleteFolderTarget = null }) { Text("Cancel") }
                    TextButton(onClick = {
                        deleteFolderTarget = null
                        if (inFolder) viewModel.deleteFolder(folderId, deleteNotes = true) { onBack() }
                        else viewModel.deleteFoldersWithUndo(listOf(folderId), deleteNotes = true)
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

    if (showFilterPicker) {
        TagPickerDialog(
            title = "Filter by tags",
            tags = tags,
            selectedTagIds = selectedTagIds,
            onToggle = { tag ->
                selectedTagIds = if (tag.id in selectedTagIds) selectedTagIds - tag.id else selectedTagIds + tag.id
            },
            onDismiss = { showFilterPicker = false },
            onManageTags = { showFilterPicker = false; tagPickerTarget = null; showNewChatDialog = false; onOpenManageTags() },
            onClear = { selectedTagIds = emptySet() }
        )
    }

    tagPickerTarget?.let { item ->
        val chatSelection = (chatTags[item.id] ?: emptyList()).map { it.id }
        TagPickerDialog(
            title = "Tags",
            tags = tags,
            selectedTagIds = chatSelection.toSet(),
            onToggle = { tag ->
                val next = if (tag.id in chatSelection) chatSelection - tag.id else chatSelection + tag.id
                viewModel.setChatTags(item.id, next)
            },
            onDismiss = { tagPickerTarget = null },
            maxSelectable = MAX_TAGS_PER_CHAT,
            onCreateTag = { name, color ->
                viewModel.addTag(name, color) { id ->
                    if (chatSelection.size < MAX_TAGS_PER_CHAT) viewModel.setChatTags(item.id, chatSelection + id)
                }
            },
            onManageTags = { showFilterPicker = false; tagPickerTarget = null; showNewChatDialog = false; onOpenManageTags() }
        )
    }

    if (showExportSelectedSheet) {
        val ids = visibleChats.map { it.id }.filter { it in selectedIds }
        ExportBottomSheet(
            title = "Export & share",
            subtitle = "${ids.size} selected",
            actions = listOf(
                ExportAction(
                    icon = Icons.Filled.Backup,
                    title = "Export for Chat Notes",
                    subtitle = "One re-importable file, keeps tags and threads",
                    onClick = { viewModel.exportChatsAsJson(ids); exitSelectMode() }
                ),
                ExportAction(
                    icon = Icons.Filled.Description,
                    title = "Export as MD",
                    subtitle = "One Markdown file per note",
                    onClick = { viewModel.exportChats(ids, ExportFormat.MARKDOWN); exitSelectMode() }
                ),
                ExportAction(
                    icon = Icons.Filled.TextSnippet,
                    title = "Export as TXT",
                    subtitle = "One plain text file per note",
                    onClick = { viewModel.exportChats(ids, ExportFormat.PLAIN_TEXT); exitSelectMode() }
                )
            ),
            onDismiss = { showExportSelectedSheet = false }
        )
    }

    if (showDeleteSelectedConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedConfirm = false },
            title = { Text("Delete ${selectedIds.size} ${if (selectedIds.size == 1) "chat" else "chats"}?") },
            text = { Text("They and all their notes will be permanently deleted.") },
            confirmButton = {
                DialogConfirmButton(onClick = {
                    viewModel.deleteChatsWithUndo(selectedIds.toList())
                    showDeleteSelectedConfirm = false
                    exitSelectMode()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSelectedConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteSelectedFoldersConfirm) {
        val count = selectedIds.size
        AlertDialog(
            onDismissRequest = { showDeleteSelectedFoldersConfirm = false },
            title = { Text("Delete $count ${if (count == 1) "folder" else "folders"}?") },
            text = { Text("Delete only the folders, or the folders and every note inside them?") },
            confirmButton = {
                DialogConfirmButton(onClick = {
                    viewModel.deleteFoldersWithUndo(selectedIds.toList(), deleteNotes = false)
                    showDeleteSelectedFoldersConfirm = false
                    exitSelectMode()
                }) { Text("Folders only") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDeleteSelectedFoldersConfirm = false }) { Text("Cancel") }
                    TextButton(onClick = {
                        viewModel.deleteFoldersWithUndo(selectedIds.toList(), deleteNotes = true)
                        showDeleteSelectedFoldersConfirm = false
                        exitSelectMode()
                    }) { Text("Folders & notes") }
                }
            }
        )
    }

    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete chat?") },
            text = { Text("\"${item.title}\" and all its notes will be permanently deleted.") },
            confirmButton = {
                DialogConfirmButton(onClick = {
                    viewModel.deleteChatsWithUndo(listOf(item.id))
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
    selectionMode: Boolean,
    selected: Boolean,
    onSelectToggle: () -> Unit,
    onSelect: () -> Unit,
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

    Box(
        modifier = Modifier.background(
            if (selected) MaterialTheme.chatColors.primary.copy(alpha = 0.22f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = if (selectionMode) onSelectToggle else onClick,
                    onLongClick = if (selectionMode) onSelectToggle else ({ menuExpanded = true })
                )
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

        if (menuExpanded) {
            ActionBottomSheet(
                title = item.title,
                onDismiss = { menuExpanded = false },
                actions = listOf(
                    SheetAction(Icons.Filled.Check, "Select", onClick = onSelect),
                    SheetAction(Icons.Filled.PushPin, if (item.pinned) "Unpin" else "Pin", onClick = onTogglePin),
                    SheetAction(Icons.Filled.Edit, "Rename", onClick = onRename),
                    SheetAction(Icons.AutoMirrored.Filled.Label, "Tags", onClick = onManageTags),
                    SheetAction(Icons.Filled.CreateNewFolder, "Add to folder", onClick = onMoveToFolder),
                    SheetAction(Icons.Filled.Share, "Export", onClick = onExport),
                    SheetAction(
                        if (archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                        if (archived) "Unarchive" else "Archive",
                        onClick = onToggleArchive
                    ),
                    SheetAction(Icons.Filled.Delete, "Delete", danger = true, onClick = onDelete)
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderRow(
    item: FolderListItem,
    selectionMode: Boolean,
    selected: Boolean,
    onSelectToggle: () -> Unit,
    onSelect: () -> Unit,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onToggleShowInMainLists: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.background(
            if (selected) MaterialTheme.chatColors.primary.copy(alpha = 0.22f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = if (selectionMode) onSelectToggle else onClick,
                    onLongClick = if (selectionMode) onSelectToggle else ({ menuExpanded = true })
                )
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

        if (menuExpanded) {
            ActionBottomSheet(
                title = item.title,
                onDismiss = { menuExpanded = false },
                actions = listOf(
                    SheetAction(Icons.Filled.Check, "Select", onClick = onSelect),
                    SheetAction(Icons.Filled.PushPin, if (item.pinned) "Unpin" else "Pin", onClick = onTogglePin),
                    SheetAction(Icons.Filled.Edit, "Rename folder", onClick = onRename),
                    SheetAction(
                        if (item.showInMainLists) Icons.Filled.Archive else Icons.Filled.Notes,
                        if (item.showInMainLists) "Hide notes from main lists" else "Show notes in main lists",
                        sub = if (item.showInMainLists) "Search still finds them" else null,
                        onClick = onToggleShowInMainLists
                    ),
                    SheetAction(Icons.Filled.Share, "Export folder", onClick = onExport),
                    SheetAction(Icons.Filled.Delete, "Delete folder", danger = true, onClick = onDelete)
                )
            )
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
                tint = MaterialTheme.chatColors.primary,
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


/** A tab of the main bottom bar: the selected one is accent-coloured and shown on a tinted circle. */
@Composable
private fun BottomTabButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.chatColors.primary
    IconButton(
        onClick = onClick,
        modifier = if (selected) {
            Modifier.background(accent.copy(alpha = 0.18f), CircleShape)
        } else {
            Modifier
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
