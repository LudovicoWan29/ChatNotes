package com.chatnotes.app.ui.chat

import android.widget.Toast
import com.chatnotes.app.ui.components.DialogConfirmButton
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.core.view.ViewCompat
import kotlinx.coroutines.flow.first
import androidx.core.view.WindowInsetsCompat

import sh.calvin.reorderable.rememberReorderableLazyListState
import sh.calvin.reorderable.ReorderableItem

import com.chatnotes.app.export.ExportFormat
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.decodeTableRow
import com.chatnotes.app.data.tableRowPreview
import com.chatnotes.app.ui.components.AppDropdownMenu
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.ExportAction
import com.chatnotes.app.ui.components.ExportBottomSheet
import com.chatnotes.app.ui.components.MessageBubble
import com.chatnotes.app.data.TableSort
import com.chatnotes.app.data.nextFor
import com.chatnotes.app.data.sortedForTable
import com.chatnotes.app.ui.components.TableDataRow
import com.chatnotes.app.ui.components.TableHeaderRow
import com.chatnotes.app.ui.components.TableRowDialog
import com.chatnotes.app.ui.components.LinkDialog
import com.chatnotes.app.ui.components.TextInputDialog
import com.chatnotes.app.util.PastedUrl
import com.chatnotes.app.util.applyLink
import com.chatnotes.app.util.detectPastedUrl
import com.chatnotes.app.ui.rememberFileExportLauncher
import com.chatnotes.app.ui.rememberShareTextLauncher
import com.chatnotes.app.ui.theme.chatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    onChatDeleted: () -> Unit,
    onOpenThread: (Long) -> Unit,
    onGoBackHome: () -> Unit
) {
    val chat by viewModel.chat.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    fun notifyThreadIncomplete() {
        Toast.makeText(context, "Check all the items in its thread first", Toast.LENGTH_SHORT).show()
    }
    val messageTree by viewModel.messageTree.collectAsState()
    val prefs = remember { context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE) }
    // Message ids are unique across chats, so one saved set covers every checklist.
    var collapsedIds by remember {
        mutableStateOf(
            prefs.getStringSet("checklist_collapsed_ids", emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()
        )
    }
    fun updateCollapsed(ids: Set<Long>) {
        collapsedIds = ids
        prefs.edit().putStringSet("checklist_collapsed_ids", ids.map { it.toString() }.toSet()).apply()
    }
    // Checklist thread view: NESTED (threads indented below their item), FLAT (all items together) or SEPARATE (one screen per thread).
    var threadMode by remember {
        mutableStateOf(
            prefs.getString("checklist_thread_mode", null)
                ?: if (prefs.getBoolean("checklist_unified_threads", true)) "NESTED" else "SEPARATE"
        )
    }
    val nestedView = threadMode == "NESTED"
    val flatView = threadMode == "FLAT"
    val treeView = nestedView || flatView
    val threadReplyCounts by viewModel.threadReplyCounts.collectAsState()
    val originChatTitle by viewModel.originChatTitle.collectAsState()

    var menuExpanded by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showConvertConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Message?>(null) }
    var deleteMessageTarget by remember { mutableStateOf<Message?>(null) }
    var moveToNewChatIds by remember { mutableStateOf<Set<Long>?>(null) }
    var moveMessageTarget by remember { mutableStateOf<Message?>(null) }
    var isSelectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }
    fun exitSelectMode() {
        isSelectMode = false
        selectedIds = emptySet()
    }
    fun toggleSelected(id: Long) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }
    /** "Select" from a message's long-press menu: starts the selection, or adds to / removes from it. */
    fun selectFromMenu(id: Long) {
        isSelectMode = true
        toggleSelected(id)
    }
    // Drop ids of messages that no longer exist (e.g. just deleted from the long-press menu).
    LaunchedEffect(messages) {
        val existing = messages.mapTo(mutableSetOf()) { it.id }
        if (!existing.containsAll(selectedIds)) selectedIds = selectedIds.intersect(existing)
    }
    BackHandler(enabled = isSelectMode) { exitSelectMode() }
    var showExportSheet by remember { mutableStateOf(false) }
    var showAddRowDialog by remember { mutableStateOf(false) }
    var editRowTarget by remember { mutableStateOf<Message?>(null) }
    val tableColumns by viewModel.tableColumns.collectAsState()

    val listState = rememberLazyListState()
    val inputFocusRequester = remember { FocusRequester() }
    var isMoveMode by remember { mutableStateOf(false) }
    var tableSort by remember { mutableStateOf<TableSort?>(null) }
    val sortedTableRows = remember(messages, tableColumns, tableSort) {
        messages.sortedForTable(tableColumns, tableSort)
    }
    var workingMessages by remember { mutableStateOf<List<Message>>(emptyList()) }

    val chatType = chat?.type
    LaunchedEffect(messages.size, chatType) {
        // The chat loads separately from its messages; wait for it so a checklist isn't treated as a note.
        if (messages.isEmpty() || chatType == null) return@LaunchedEffect
        // Don't scroll until the list has actually been laid out with these items.
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it >= messages.size }
        if (chatType == ChatType.CHECKLIST) {
            // Unchecked items are listed first; end on the last of them, not on the checked tail.
            val target = messages.count { !it.checked } - 1
            if (target < 0) {
                listState.animateScrollToItem(0)
                return@LaunchedEffect
            }
            listState.animateScrollToItem(target)
            // Scrolling an item to the top can't go past the end of the list, so line the item up
            // with the bottom edge of the viewport instead.
            val info = listState.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.index == target } ?: return@LaunchedEffect
            val gap = (info.viewportEndOffset - info.afterContentPadding) - (item.offset + item.size)
            if (gap > 0) listState.animateScrollBy(-gap.toFloat())
        } else {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val exportLauncher = rememberFileExportLauncher()
    LaunchedEffect(viewModel) {
        viewModel.exportRequests.collect { request -> exportLauncher(request) }
    }
    val shareLauncher = rememberShareTextLauncher()
    LaunchedEffect(viewModel) {
        viewModel.shareRequests.collect { content -> shareLauncher(content) }
    }

    val reorderableLazyListState = rememberReorderableLazyListState(listState) { from, to ->
        workingMessages = workingMessages.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }
    val currentChat = chat ?: return
    val displayTitle = if (currentChat.parentChatId != null) originChatTitle else currentChat.title
    val isChecklist = currentChat.type == ChatType.CHECKLIST
    val isTable = currentChat.type == ChatType.TABLE

    var inputText by rememberSaveable(currentChat.id) { mutableStateOf(currentChat.draftText) }
    var pendingLink by remember { mutableStateOf<PastedUrl?>(null) }
    // Editing a message reuses the bottom input box; the draft in [inputText] is left untouched.
    var editValue by remember(editTarget?.id) {
        val t = editTarget?.text ?: ""
        mutableStateOf(TextFieldValue(t, TextRange(t.length)))
    }
    LaunchedEffect(editTarget?.id) {
        if (editTarget != null) inputFocusRequester.requestFocus()
    }
    LaunchedEffect(isSelectMode, isMoveMode) {
        if (isSelectMode || isMoveMode) editTarget = null
    }
    BackHandler(enabled = editTarget != null) { editTarget = null }
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (isSelectMode) {
                        IconButton(onClick = { exitSelectMode() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel selection")
                        }
                    } else {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    if (isSelectMode) Text("${selectedIds.size} selected", fontWeight = FontWeight.Medium)
                    else Row(verticalAlignment = Alignment.CenterVertically) {
                        ChatAvatar(emoji = currentChat.emoji, colorSeed = currentChat.colorSeed, size = 36.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            displayTitle?.let {
                                Text(
                                    text = it,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (currentChat.parentChatId != null) {
                                currentChat.title.let {
                                    Text(
                                        text = it.substringBefore('\n'),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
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
                    if (isSelectMode) {
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = {
                                val picked = messages.filter { it.id in selectedIds }
                                val text = picked.joinToString("\n") {
                                    if (isTable) tableRowPreview(decodeTableRow(it.text)) else it.text
                                }
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied ${picked.size}", Toast.LENGTH_SHORT).show()
                                exitSelectMode()
                            }
                        ) { Icon(Icons.Filled.ContentCopy, contentDescription = "Copy selected") }
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = { moveToNewChatIds = selectedIds }
                        ) { Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = "Move to new chat") }
                        IconButton(
                            enabled = selectedIds.isNotEmpty(),
                            onClick = { showDeleteSelectedConfirm = true }
                        ) { Icon(Icons.Filled.Delete, contentDescription = "Delete selected") }
                    } else {
                    if (isChecklist) {
                        IconButton(onClick = {
                            threadMode = when (threadMode) { "NESTED" -> "FLAT"; "FLAT" -> "SEPARATE"; else -> "NESTED" }
                            prefs.edit().putString("checklist_thread_mode", threadMode).apply()
                        }) {
                            Icon(
                                when (threadMode) {
                                    "NESTED" -> Icons.Filled.UnfoldMore
                                    "FLAT" -> Icons.AutoMirrored.Filled.ViewList
                                    else -> Icons.Filled.AccountTree
                                },
                                contentDescription = when (threadMode) {
                                    "NESTED" -> "Show all items together"
                                    "FLAT" -> "Show threads in separate views"
                                    else -> "Show threads nested below items"
                                }
                            )
                        }
                    }
                    IconButton(onClick = { onGoBackHome() }) {
                        Icon(Icons.Filled.Home, contentDescription = "Home")
                    }
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    AppDropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Export", color = MaterialTheme.chatColors.primaryText) },
                            onClick = { menuExpanded = false; showExportSheet = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Select", color = MaterialTheme.chatColors.primaryText) },
                            enabled = messages.isNotEmpty(),
                            onClick = { menuExpanded = false; selectedIds = emptySet(); isSelectMode = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Reorder", color = MaterialTheme.chatColors.primaryText) },
                            enabled = messages.size >= 2,
                            onClick = { menuExpanded = false; workingMessages = messages; isMoveMode = true }
                        )
                        if (!isChecklist && !isTable) {
                            DropdownMenuItem(
                                text = { Text("Convert to checklist", color = MaterialTheme.chatColors.primaryText) },
                                enabled = messages.isNotEmpty(),
                                onClick = { menuExpanded = false; showConvertConfirm = true }
                            )
                        }
                        DropdownMenuItem(text = { Text("Clear messages", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; showClearConfirm = true })
                        DropdownMenuItem(text = { Text("Delete chat", color = MaterialTheme.chatColors.primaryText) }, onClick = { menuExpanded = false; showDeleteConfirm = true })
                    }
                    }
                }
            )
        },
        bottomBar = {
            if (isSelectMode) {
                // No input bar while selecting.
            } else if (isMoveMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { isMoveMode = false }) { Text("Cancel") }
                    TextButton(onClick = {
                        viewModel.reorderMessages(workingMessages)
                        isMoveMode = false
                    }) { Text("Done") }
                }
            } else if (isTable) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { showAddRowDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.chatColors.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add row")
                    }
                }
            } else {
                val fieldColors = TextFieldDefaults.colors(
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
                )
                val editing = editTarget
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    val fieldModifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .heightIn(max = if (editing != null) (screenHeightDp * 0.4f).dp else 140.dp)
                        .focusRequester(inputFocusRequester)
                    if (editing != null) {
                        TextField(
                            value = editValue,
                            onValueChange = { new ->
                                pendingLink = detectPastedUrl(editValue.text, new.text)
                                editValue = new
                            },
                            modifier = fieldModifier,
                            shape = RoundedCornerShape(22.dp),
                            colors = fieldColors,
                            trailingIcon = {
                                IconButton(
                                    enabled = editValue.text.isNotBlank(),
                                    onClick = {
                                        viewModel.editMessage(editing, editValue.text)
                                        editTarget = null
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Save",
                                        tint = if (editValue.text.isNotBlank()) MaterialTheme.chatColors.primary else MaterialTheme.chatColors.placeholder
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )
                    } else {
                        TextField(
                            value = inputText,
                            onValueChange = { new ->
                                pendingLink = detectPastedUrl(inputText, new)
                                inputText = new
                                viewModel.saveDraft(new)
                            },
                            modifier = fieldModifier.onGloballyPositioned {
                                if (messages.isEmpty()) {
                                    inputFocusRequester.requestFocus()
                                }
                            },
                            placeholder = { Text(if (isChecklist) "Add item…" else "Write a note…") },
                            shape = RoundedCornerShape(22.dp),
                            colors = fieldColors,
                            trailingIcon = {
                                AnimatedVisibility(
                                    visible = inputText.isNotBlank(),
                                    enter = scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                                    exit = scaleOut() + fadeOut()
                                ) {
                                    IconButton(
                                        onClick = {
                                            viewModel.sendMessage(inputText)
                                            inputText = ""
                                            viewModel.saveDraft("")
                                        }
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send",
                                            tint = MaterialTheme.chatColors.primary
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (isMoveMode) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        items(workingMessages, key = { it.id }) { message ->
                            ReorderableItem(reorderableLazyListState, key = message.id) { _ ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(modifier = Modifier.draggableHandle(), onClick = {}) {
                                        Icon(Icons.Filled.DragIndicator, contentDescription = "Drag to reorder")
                                    }
                                    if (isTable) {
                                        Text(
                                            text = tableRowPreview(decodeTableRow(message.text)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 2.dp, horizontal = 8.dp),
                                            color = MaterialTheme.chatColors.primaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        MessageBubble(
                                            message = message,
                                            modifier = Modifier.padding(vertical = 2.dp),
                                            hasThread = (threadReplyCounts[message.id] ?: 0) > 0,
                                            threadCount = threadReplyCounts[message.id] ?: 0,
                                            checklist = isChecklist,
                                            onEdit = {}, onDelete = {}, onCopy = {}, onOpenThread = {}
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (isTable) {
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TableHeaderRow(
                                columns = tableColumns,
                                sort = tableSort,
                                onSortClick = { tableSort = tableSort.nextFor(it) }
                            )
                            if (messages.isEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No rows yet. Tap “Add row” below.",
                                        modifier = Modifier.padding(24.dp),
                                        color = MaterialTheme.chatColors.secondaryText
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                ) {
                                    itemsIndexed(sortedTableRows, key = { _, message -> message.id }) { index, message ->
                                        if (index > 0) HorizontalDivider()
                                        TableDataRow(
                                            cells = decodeTableRow(message.text),
                                            columns = tableColumns,
                                            hasThread = (threadReplyCounts[message.id] ?: 0) > 0,
                                            threadCount = threadReplyCounts[message.id] ?: 0,
                                            onEdit = { editRowTarget = message },
                                            selectionMode = isSelectMode,
                                            selected = message.id in selectedIds,
                                            onSelectToggle = { toggleSelected(message.id) },
                                            onOpenThread = {
                                                viewModel.openThread(message) { threadId ->
                                                    onOpenThread(threadId)
                                                }
                                            },
                                            onDelete = { deleteMessageTarget = message },
                                            onMoveToNewChat = { moveToNewChatIds = setOf(message.id) },
                                            onSelect = { selectFromMenu(message.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (messages.isEmpty()) {
                    Text(
                        text = "No notes yet. Write your first message below.",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        color = MaterialTheme.chatColors.secondaryText
                    )
                } else {
                    val uncheckedMessages = if (isChecklist) messages.filter { !it.checked } else messages
                    val checkedMessages = if (isChecklist) messages.filter { it.checked } else emptyList()
                    // Flat view: the first line of the item each thread entry belongs to.
                    val parentCaptions: Map<Long, String> = remember(messageTree, currentChat.id) {
                        val textById = messageTree.associate { it.message.id to it.message.text }
                        messageTree.filter { it.message.chatId != currentChat.id && it.threadOwnerId != null }
                            .mapNotNull { n -> textById[n.threadOwnerId]?.let { n.message.id to "↳ " + it.substringBefore('\n') } }
                            .toMap()
                    }
                    @Composable
                    fun Bubble(message: Message, depth: Int) {
                        val nested = depth > 0
                        MessageBubble(
                            message = message,
                            modifier = Modifier.padding(start = 20.dp * depth, top = 3.dp, bottom = 3.dp),
                            hasThread = (threadReplyCounts[message.id] ?: 0) > 0 && !flatView,
                            caption = if (flatView) parentCaptions[message.id] else null,
                            threadCount = threadReplyCounts[message.id] ?: 0,
                            threadExpanded = if (isChecklist && nestedView) message.id !in collapsedIds else null,
                            checklist = isChecklist,
                            onToggleChecked = { viewModel.toggleMessageChecked(message, onBlocked = ::notifyThreadIncomplete) },
                            onEdit = { editTarget = message },
                            onDelete = { deleteMessageTarget = message },
                            onCopy = { clipboardManager.setText(AnnotatedString(message.text)) },
                            onOpenThread = {
                                if (isChecklist && nestedView) {
                                    updateCollapsed(if (message.id in collapsedIds) collapsedIds - message.id else collapsedIds + message.id)
                                } else {
                                    viewModel.openThread(message) { threadId -> onOpenThread(threadId) }
                                }
                            },
                            selectionMode = isSelectMode,
                            selected = message.id in selectedIds,
                            onSelectToggle = { toggleSelected(message.id) },
                            onMoveToThread = if (messages.size > 1 && !nested) {
                                { moveMessageTarget = message }
                            } else {
                                null
                            },
                            onReplyInThread = { viewModel.openThread(message) { threadId -> onOpenThread(threadId) } },
                            onMoveToNewChat = { moveToNewChatIds = setOf(message.id) },
                            onSelect = { selectFromMenu(message.id) }
                        )
                    }
                    // Unified view: every item followed by its thread's items, indented.
                    val unifiedEntries: Pair<List<Pair<Message, Int>>, List<Pair<Message, Int>>> = remember(messageTree, currentChat.id, threadMode, isChecklist, collapsedIds) {
                        if (!(isChecklist && treeView)) emptyList<Pair<Message, Int>>() to emptyList() else {
                            val byOwner = messageTree.filter { it.message.chatId != currentChat.id }
                                .groupBy { it.threadOwnerId }
                            fun flatten(m: Message, depth: Int, out: MutableList<Pair<Message, Int>>) {
                                out += m to (if (flatView) 0 else depth)
                                if (!flatView && m.id in collapsedIds) return
                                val kids = byOwner[m.id].orEmpty().map { it.message }
                                (kids.filter { !it.checked } + kids.filter { it.checked }).forEach { flatten(it, depth + 1, out) }
                            }
                            val roots = messageTree.filter { it.message.chatId == currentChat.id }.map { it.message }
                            fun section(list: List<Message>) = mutableListOf<Pair<Message, Int>>().also { out -> list.forEach { flatten(it, 0, out) } }
                            if (flatView) {
                                val all = section(roots)
                                all.filter { !it.first.checked } to all.filter { it.first.checked }
                            } else {
                                section(roots.filter { !it.checked }) to section(roots.filter { it.checked })
                            }
                        }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        if (isChecklist && treeView) {
                            val (open, done) = unifiedEntries
                            items(open, key = { it.first.id }) { Bubble(it.first, it.second) }
                            if (open.isNotEmpty() && done.isNotEmpty()) {
                                item(key = "checked-divider") {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        color = MaterialTheme.chatColors.secondaryText.copy(alpha = 0.4f)
                                    )
                                }
                            }
                            items(done, key = { it.first.id }) { Bubble(it.first, it.second) }
                        } else {
                            items(uncheckedMessages, key = { it.id }) { Bubble(it, 0) }
                            if (checkedMessages.isNotEmpty() && uncheckedMessages.isNotEmpty()) {
                                item(key = "checked-divider") {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        color = MaterialTheme.chatColors.secondaryText.copy(alpha = 0.4f)
                                    )
                                }
                            }
                            items(checkedMessages, key = { it.id }) { Bubble(it, 0) }
                        }
                    }
                }
            } // Box
        } // Column
    }

    if (showExportSheet) {
        ExportBottomSheet(
            title = "Export & share",
            subtitle = currentChat.title,
            actions = if (isTable) {
                listOf(
                    ExportAction(
                        icon = Icons.Filled.TableChart,
                        title = "Export as CSV",
                        subtitle = "Spreadsheet-compatible file",
                        onClick = { viewModel.exportChat(ExportFormat.CSV) }
                    ),
                    ExportAction(
                        icon = Icons.Filled.Description,
                        title = "Export as MD",
                        subtitle = "Markdown table",
                        onClick = { viewModel.exportChat(ExportFormat.MARKDOWN) }
                    )
                )
            } else {
                listOf(
                    ExportAction(
                        icon = Icons.Filled.Backup,
                        title = "Export for Chat Notes",
                        subtitle = "Re-importable, keeps tags and threads",
                        onClick = { viewModel.exportChatAsJson() }
                    ),
                    ExportAction(
                        icon = Icons.Filled.Description,
                        title = "Export as MD",
                        subtitle = "Markdown document",
                        onClick = { viewModel.exportChat(ExportFormat.MARKDOWN) }
                    ),
                    ExportAction(
                        icon = Icons.AutoMirrored.Filled.TextSnippet,
                        title = "Export as TXT",
                        subtitle = "Plain text file",
                        onClick = { viewModel.exportChat(ExportFormat.PLAIN_TEXT) }
                    ),
                    ExportAction(
                        icon = Icons.Filled.Share,
                        title = "Share raw text",
                        subtitle = "Send the markdown source",
                        onClick = { viewModel.shareChatAsText() }
                    )
                )
            },
            onDismiss = { showExportSheet = false }
        )
    }

    if (showRenameDialog) {
        TextInputDialog(
            title = "Rename note",
            initialValue = currentChat.title,
            confirmLabel = "Rename",
            onDismiss = { showRenameDialog = false },
            onConfirm = { newTitle -> viewModel.renameChat(newTitle); showRenameDialog = false }
        )
    }

    pendingLink?.let { pasted ->
        LinkDialog(
            url = pasted.url,
            onConfirm = { label, url ->
                if (editTarget != null) {
                    val t = applyLink(editValue.text, pasted, label, url)
                    editValue = TextFieldValue(t, TextRange(t.length))
                } else {
                    inputText = applyLink(inputText, pasted, label, url)
                    viewModel.saveDraft(inputText)
                }
                pendingLink = null
            },
            onDismiss = { pendingLink = null }
        )
    }

    if (showAddRowDialog) {
        TableRowDialog(
            title = "Add row",
            columns = tableColumns,
            onDismiss = { showAddRowDialog = false },
            onConfirm = { cells ->
                viewModel.addTableRow(cells)
                showAddRowDialog = false
            }
        )
    }

    editRowTarget?.let { message ->
        TableRowDialog(
            title = "Edit row",
            columns = tableColumns,
            initialValues = decodeTableRow(message.text),
            onDismiss = { editRowTarget = null },
            onConfirm = { cells ->
                viewModel.editTableRow(message, cells)
                editRowTarget = null
            }
        )
    }

    moveMessageTarget?.let { moving ->
        AlertDialog(
            onDismissRequest = { moveMessageTarget = null },
            title = { Text("Move into the thread of…") },
            text = {
                LazyColumn {
                    items(messages.filter { it.id != moving.id }, key = { it.id }) { candidate ->
                        Text(
                            text = candidate.text,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.chatColors.primaryText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.moveMessageIntoThread(moving.id, candidate.id)
                                    moveMessageTarget = null
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { moveMessageTarget = null }) { Text("Cancel") } }
        )
    }

    deleteMessageTarget?.let { message ->
        AlertDialog(
            onDismissRequest = { deleteMessageTarget = null },
            title = { Text(if (isTable) "Delete row?" else "Delete message?") },
            text = {
                Text(
                    if (isTable) "This row will be permanently deleted." else "This note will be permanently deleted."
                )
            },
            confirmButton = {
                DialogConfirmButton(onClick = {
                    viewModel.deleteMessage(message)
                    deleteMessageTarget = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteMessageTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteSelectedConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedConfirm = false },
            title = { Text("Delete ${selectedIds.size} ${if (selectedIds.size == 1) "item" else "items"}?") },
            text = { Text("Their threads are deleted too. This can't be undone.") },
            confirmButton = {
                DialogConfirmButton(onClick = {
                    viewModel.deleteMessages(messages.filter { it.id in selectedIds })
                    showDeleteSelectedConfirm = false
                    exitSelectMode()
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteSelectedConfirm = false }) { Text("Cancel") } }
        )
    }

    moveToNewChatIds?.let { ids ->
        val first = messages.firstOrNull { it.id in ids } ?: messageTree.firstOrNull { it.message.id in ids }?.message
        var newChatName by remember(ids) {
            mutableStateOf(
                first?.let { if (isTable) tableRowPreview(decodeTableRow(it.text)) else it.text.substringBefore('\n') } ?: ""
            )
        }
        AlertDialog(
            onDismissRequest = { moveToNewChatIds = null },
            title = { Text("Move to a new chat?") },
            text = {
                Column {
                    Text("${if (ids.size == 1) "This item" else "These ${ids.size} items"} will move to a new chat, with ${if (ids.size == 1) "its thread" else "their threads"}.")
                    OutlinedTextField(
                        value = newChatName,
                        onValueChange = { newChatName = it },
                        label = { Text("Chat name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    )
                }
            },
            confirmButton = {
                DialogConfirmButton(enabled = newChatName.isNotBlank(), onClick = {
                    moveToNewChatIds = null
                    viewModel.moveToNewChat(ids, newChatName) { ok ->
                        Toast.makeText(context, if (ok) "Moved to a new chat" else "Nothing moved", Toast.LENGTH_SHORT).show()
                    }
                    exitSelectMode()
                }) { Text("Move") }
            },
            dismissButton = { TextButton(onClick = { moveToNewChatIds = null }) { Text("Cancel") } }
        )
    }

    if (showConvertConfirm) {
        AlertDialog(
            onDismissRequest = { showConvertConfirm = false },
            title = { Text("Convert to checklist?") },
            text = { Text("Every message becomes an unchecked checklist item.") },
            confirmButton = {
                DialogConfirmButton(onClick = { viewModel.convertToChecklist(); showConvertConfirm = false }) { Text("Convert") }
            },
            dismissButton = { TextButton(onClick = { showConvertConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear messages?") },
            text = { Text("All notes in this chat will be permanently deleted.") },
            confirmButton = {
                DialogConfirmButton(onClick = { viewModel.clearMessages(); showClearConfirm = false }) { Text("Clear") }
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
                DialogConfirmButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteChatAndNotify(onChatDeleted)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
