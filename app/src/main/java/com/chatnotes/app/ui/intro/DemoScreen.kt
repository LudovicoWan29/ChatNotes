package com.chatnotes.app.ui.intro

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.Tag
import com.chatnotes.app.ui.components.AppDropdownMenu
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.MessageBubble
import com.chatnotes.app.ui.components.TagChip
import com.chatnotes.app.ui.components.TagPickerDialog
import com.chatnotes.app.ui.components.ThreadContextBanner
import com.chatnotes.app.ui.components.TagsPickerButton
import com.chatnotes.app.ui.theme.chatColors
import com.svenjacobs.reveal.Reveal
import com.svenjacobs.reveal.RevealCanvas
import com.svenjacobs.reveal.RevealOverlayArrangement
import com.svenjacobs.reveal.RevealShape
import com.svenjacobs.reveal.rememberRevealCanvasState
import com.svenjacobs.reveal.rememberRevealState
import com.svenjacobs.reveal.revealable
import kotlinx.coroutines.delay

private enum class DemoStep(
    val title: String,
    val body: String,
    /** The user has to do something (open, type, swipe); tapping the highlight lets them try it. */
    val interactive: Boolean = false,
    val shape: RevealShape = RevealShape.RoundRect(12.dp)
) {
    TABS(
        "Your lists",
        "Switch between Folders, Notes, Checklists and Tables with these tabs. " +
            "Folders group related notes; a folder can even hide its notes from the main lists."
    ),
    FILTER(
        "Tags",
        "Give each note up to 3 colored tags (long-press a note → Tags), then filter the list by them here. " +
            "You can create, rename and recolor tags from Manage tags.",
        interactive = true,
        shape = RevealShape.Circle
    ),
    NEW(
        "New notes",
        "Tap + to start a note, a checklist, a table or a folder.",
        interactive = true,
        shape = RevealShape.Circle
    ),
    NOTE(
        "Open a note",
        "Tap this note to open it. Long-press a note instead for pin, rename, tags, folder, export, " +
            "archive and delete.",
        interactive = true
    ),
    INPUT(
        "Write a note",
        "Type here and tap send: each line becomes a message. Try it now!",
        interactive = true,
        shape = RevealShape.RoundRect(28.dp)
    ),
    MENU(
        "More options",
        "Export the note, select several messages, reorder them or clear the chat from this menu.",
        interactive = true,
        shape = RevealShape.Circle
    ),
    SWIPE(
        "Swipe to open a thread",
        "Swipe a message to the right to open its thread, a private side conversation attached to " +
            "that message. Give it a try!",
        interactive = true
    ),
    THREAD(
        "Your thread",
        "This is the message's thread: replies you write here stay attached to it. From now on that " +
            "message shows an arrow on its right; tap it, or swipe again, to come back here."
    ),
    HOME(
        "Back home",
        "Tap Home to jump straight back to your list, from any note or thread.",
        interactive = true,
        shape = RevealShape.Circle
    )
}

private val DEMO_TAGS = listOf(
    Tag(id = 1, name = "Idea", color = 0xFF1E88E5.toInt()),
    Tag(id = 2, name = "Important", color = 0xFFE53935.toInt()),
    Tag(id = 3, name = "Personal", color = 0xFF43A047.toInt())
)
private val DEMO_TAG = DEMO_TAGS.first()

/** Steps where tapping the highlight opens the real menu or dialog; closing it moves on. */
private val OPENS_REAL_UI = setOf(DemoStep.NEW, DemoStep.FILTER, DemoStep.MENU)

/**
 * A guided hands-on tour on a sandbox note: a small replica of the list and chat screens where each
 * tool is highlighted in turn (circle/rounded spotlight via the Reveal library) and the key gestures
 * are tried for real. Nothing here touches the database.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen(onFinish: () -> Unit) {
    val canvasState = rememberRevealCanvasState()
    val revealState = rememberRevealState()
    var stepIndex by rememberSaveable { mutableStateOf(0) }
    var waiting by remember { mutableStateOf(false) } // overlay hidden while the user tries the action
    // Steps whose highlighted button opens the real menu/dialog: which one is currently open.
    var panel by remember { mutableStateOf<DemoStep?>(null) }
    var filterTagIds by remember { mutableStateOf(emptySet<Long>()) }
    var atHome by remember { mutableStateOf(false) } // Home was tapped: back on the list, tour over
    var showDone by remember { mutableStateOf(false) }
    var threadOpened by rememberSaveable { mutableStateOf(false) }
    val messages = remember {
        mutableStateListOf(
            Message(id = 1, chatId = 0, text = "Welcome! Every message you send lives in this note.", createdAt = 0)
        )
    }
    val steps = DemoStep.entries
    val step = steps[stepIndex]
    val inThread = step.ordinal >= DemoStep.THREAD.ordinal && !atHome
    val inChat = step.ordinal >= DemoStep.INPUT.ordinal && step.ordinal < DemoStep.THREAD.ordinal

    fun next() {
        waiting = false
        panel = null
        if (stepIndex < steps.lastIndex) stepIndex++ else showDone = true
    }

    // Spotlight the current step as soon as its target has been laid out.
    LaunchedEffect(stepIndex, waiting, panel, showDone) {
        if (waiting || panel != null || showDone) {
            revealState.hide()
            return@LaunchedEffect
        }
        var tries = 0
        while (!revealState.tryReveal(step) && tries < 20) {
            delay(100)
            tries++
        }
    }

    BackHandler {
        if (stepIndex > 0 && !showDone) { waiting = false; panel = null; atHome = false; stepIndex-- } else onFinish()
    }

    RevealCanvas(revealCanvasState = canvasState, modifier = Modifier.fillMaxSize()) {
        Reveal(
            revealCanvasState = canvasState,
            revealState = revealState,
            modifier = Modifier.fillMaxSize(),
            // Only the highlighted area responds; taps elsewhere on the overlay are ignored.
            onRevealableClick = { key ->
                val s = key as DemoStep
                when {
                    s == DemoStep.HOME -> { atHome = true; next() }
                    s == DemoStep.NOTE -> next()
                    s in OPENS_REAL_UI -> panel = s
                    s.interactive -> waiting = true
                    else -> next()
                }
            },
            onOverlayClick = {},
            overlayContent = { key ->
                val s = key as DemoStep
                ExplainCard(
                    step = s,
                    index = s.ordinal,
                    total = steps.size,
                    modifier = Modifier
                        .align(
                            verticalArrangement = if (s == DemoStep.TABS || s == DemoStep.NEW || s == DemoStep.INPUT) {
                                RevealOverlayArrangement.Top
                            } else {
                                RevealOverlayArrangement.Bottom
                            },
                            confineWidth = false
                        )
                        .padding(16.dp)
                )
            }
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            if (inThread) {
                DemoThread(revealState = revealState)
            } else if (inChat) {
                DemoChat(
                    revealState = revealState,
                    messages = messages,
                    hasThread = threadOpened,
                    onSend = { text ->
                        messages.add(Message(id = messages.size + 1L, chatId = 0, text = text, createdAt = 0))
                        if (step == DemoStep.INPUT) next()
                    },
                    onThread = {
                        threadOpened = true
                        if (step == DemoStep.SWIPE) next()
                    },
                    hint = if (waiting) {
                        if (step == DemoStep.INPUT) "Type a note and tap send" else "Swipe the message to the right"
                    } else {
                        null
                    },
                    onSkipHint = { next() },
                    moreMenuOpen = panel == DemoStep.MENU,
                    onMoreMenuClose = { next() }
                )
            } else {
                DemoList(
                    revealState = revealState,
                    onOpenNote = { if (step == DemoStep.NOTE) next() },
                    newMenuOpen = panel == DemoStep.NEW,
                    onNewMenuClose = { next() },
                    tagPickerOpen = panel == DemoStep.FILTER,
                    filterTagIds = filterTagIds,
                    onToggleFilterTag = { id ->
                        filterTagIds = if (id in filterTagIds) filterTagIds - id else filterTagIds + id
                    },
                    onTagPickerClose = { next() }
                )
            }

          }
        }
    }

    if (showDone) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("You're all set!") },
            text = {
                Text(
                    "That's the tour. Your real notes are waiting: tap + to write your first one. " +
                        "You can replay the tour any time from About."
                )
            },
            confirmButton = { TextButton(onClick = onFinish) { Text("Start using Chat Notes") } }
        )
    }
}

@Composable
private fun ExplainCard(step: DemoStep, index: Int, total: Int, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "${index + 1} / $total",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.chatColors.secondaryText
            )
            Spacer(modifier = Modifier.padding(top = 4.dp))
            Text(
                step.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.chatColors.primaryText
            )
            Spacer(modifier = Modifier.padding(top = 6.dp))
            Text(step.body, color = MaterialTheme.chatColors.primaryText)
            Spacer(modifier = Modifier.padding(top = 10.dp))
            Text(
                text = if (step.interactive) "Tap the highlighted area to try it" else "Tap the highlighted area to continue",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.chatColors.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoList(
    revealState: com.svenjacobs.reveal.RevealState,
    onOpenNote: () -> Unit,
    newMenuOpen: Boolean,
    onNewMenuClose: () -> Unit,
    tagPickerOpen: Boolean,
    filterTagIds: Set<Long>,
    onToggleFilterTag: (Long) -> Unit,
    onTagPickerClose: () -> Unit
) {
    if (tagPickerOpen) {
        TagPickerDialog(
            title = "Filter by tags",
            tags = DEMO_TAGS,
            selectedTagIds = filterTagIds,
            onToggle = { onToggleFilterTag(it.id) },
            onDismiss = onTagPickerClose
        )
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat Notes", fontWeight = FontWeight.Medium) },
                actions = { Icon(Icons.Filled.MoreVert, contentDescription = null, modifier = Modifier.padding(end = 12.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(
                    onClick = {},
                    containerColor = MaterialTheme.chatColors.primary,
                    contentColor = Color.White,
                    modifier = Modifier.revealable(
                        key = DemoStep.NEW,
                        state = revealState,
                        shape = RevealShape.Circle,
                        padding = PaddingValues(6.dp)
                    )
                ) { Icon(Icons.Filled.Add, contentDescription = "New") }
                AppDropdownMenu(expanded = newMenuOpen, onDismissRequest = onNewMenuClose) {
                    DropdownMenuItem(
                        text = { Text("Note", color = MaterialTheme.chatColors.primaryText) },
                        leadingIcon = { Icon(Icons.Filled.Notes, contentDescription = null) },
                        onClick = onNewMenuClose
                    )
                    DropdownMenuItem(
                        text = { Text("Checklist", color = MaterialTheme.chatColors.primaryText) },
                        leadingIcon = { Icon(Icons.Filled.CheckBox, contentDescription = null) },
                        onClick = onNewMenuClose
                    )
                    DropdownMenuItem(
                        text = { Text("Table", color = MaterialTheme.chatColors.primaryText) },
                        leadingIcon = { Icon(Icons.Filled.TableChart, contentDescription = null) },
                        onClick = onNewMenuClose
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 2.dp)
                        .revealable(key = DemoStep.TABS, state = revealState, shape = RevealShape.RoundRect(12.dp)),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = {}) { Icon(Icons.Filled.Folder, contentDescription = "Folders", tint = MaterialTheme.chatColors.primary) }
                    IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Notes", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                    IconButton(onClick = {}) { Icon(Icons.Filled.CheckBox, contentDescription = "Checklists", tint = MaterialTheme.chatColors.primary) }
                    IconButton(onClick = {}) { Icon(Icons.Filled.TableChart, contentDescription = "Tables", tint = MaterialTheme.chatColors.primary) }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) { Text("Search", color = MaterialTheme.chatColors.placeholder) }
                Spacer(modifier = Modifier.width(4.dp))
                TagsPickerButton(
                    onClick = {},
                    icon = Icons.Filled.FilterList,
                    modifier = Modifier.revealable(
                        key = DemoStep.FILTER,
                        state = revealState,
                        shape = RevealShape.Circle,
                        padding = PaddingValues(2.dp)
                    )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .revealable(key = DemoStep.NOTE, state = revealState, shape = RevealShape.RoundRect(12.dp))
                    .clickable(onClick = onOpenNote)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChatAvatar(emoji = "📝", colorSeed = 3)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Welcome note", fontWeight = FontWeight.Medium)
                    Row(modifier = Modifier.padding(top = 4.dp)) { TagChip(DEMO_TAG) }
                }
                Text("Now", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.chatColors.secondaryText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoChat(
    revealState: com.svenjacobs.reveal.RevealState,
    messages: List<Message>,
    hasThread: Boolean,
    onSend: (String) -> Unit,
    onThread: () -> Unit,
    hint: String?,
    onSkipHint: () -> Unit,
    moreMenuOpen: Boolean,
    onMoreMenuClose: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Welcome note", fontWeight = FontWeight.Medium) },
                navigationIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.padding(start = 12.dp)) },
                actions = {
                    Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Box {
                        IconButton(
                            onClick = {},
                            modifier = Modifier.revealable(
                                key = DemoStep.MENU,
                                state = revealState,
                                shape = RevealShape.Circle,
                                padding = PaddingValues(0.dp)
                            )
                        ) { Icon(Icons.Filled.MoreVert, contentDescription = "More options") }
                        AppDropdownMenu(expanded = moreMenuOpen, onDismissRequest = onMoreMenuClose) {
                            listOf("Export", "Select", "Reorder", "Clear messages", "Delete chat").forEach { label ->
                                DropdownMenuItem(
                                    text = { Text(label, color = MaterialTheme.chatColors.primaryText) },
                                    onClick = onMoreMenuClose
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
          Column {
            if (hint != null) {
                Surface(
                    color = MaterialTheme.chatColors.primary,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp)) {
                        Text(text = hint, color = Color.White, fontWeight = FontWeight.Medium)
                        TextButton(onClick = onSkipHint) { Text("Skip", color = Color.White) }
                    }
                }
            }
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .revealable(
                        key = DemoStep.INPUT,
                        state = revealState,
                        shape = RevealShape.RoundRect(28.dp),
                        padding = PaddingValues(4.dp)
                    ),
                placeholder = { Text("Write a note…") },
                shape = RoundedCornerShape(22.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.chatColors.primaryText,
                    unfocusedTextColor = MaterialTheme.chatColors.primaryText,
                    focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                    unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                ),
                trailingIcon = {
                    if (input.isNotBlank()) {
                        IconButton(onClick = { onSend(input.trim()); input = "" }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MaterialTheme.chatColors.primary)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
          }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                val first = message.id == 1L
                Box(
                    modifier = if (first) {
                        Modifier.revealable(
                            key = DemoStep.SWIPE,
                            state = revealState,
                            shape = RevealShape.RoundRect(12.dp)
                        )
                    } else {
                        Modifier
                    }
                ) {
                    MessageBubble(
                        message = message,
                        hasThread = first && hasThread,
                        onEdit = {},
                        onDelete = {},
                        onCopy = {},
                        onOpenThread = { if (first) onThread() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoThread(revealState: com.svenjacobs.reveal.RevealState) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Welcome note", fontWeight = FontWeight.Medium) },
                navigationIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.padding(start = 12.dp)) },
                actions = {
                    IconButton(
                        onClick = {},
                        modifier = Modifier.revealable(
                            key = DemoStep.HOME,
                            state = revealState,
                            shape = RevealShape.Circle,
                            padding = PaddingValues(0.dp)
                        )
                    ) { Icon(Icons.Filled.Home, contentDescription = "Home") }
                    Icon(Icons.Filled.MoreVert, contentDescription = null, modifier = Modifier.padding(end = 12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            TextField(
                value = "",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                placeholder = { Text("Write a note…") },
                shape = RoundedCornerShape(22.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedPlaceholderColor = MaterialTheme.chatColors.placeholder,
                    unfocusedPlaceholderColor = MaterialTheme.chatColors.placeholder
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ThreadContextBanner(
                parentMessageText = "Welcome! Every message you send lives in this note.",
                modifier = Modifier.revealable(
                    key = DemoStep.THREAD,
                    state = revealState,
                    shape = RevealShape.RoundRect(8.dp),
                    padding = PaddingValues(4.dp)
                )
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No replies yet", color = MaterialTheme.chatColors.secondaryText)
            }
        }
    }
}
