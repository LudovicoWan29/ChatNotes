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
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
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
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.MessageBubble
import com.chatnotes.app.ui.components.TagChip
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
        shape = RevealShape.Circle
    ),
    NEW(
        "New notes",
        "Tap + to start a note, a checklist, a table or a folder.",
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
    SWIPE(
        "Swipe to open a thread",
        "Swipe a message to the right to open its thread, a private side conversation attached to " +
            "that message. Give it a try!",
        interactive = true
    ),
    ARROW(
        "Threads at a glance",
        "Messages with replies show an arrow on their right. Tap it, or swipe again, to open the thread. " +
            "Long-press a message to copy, edit, delete or select it."
    ),
    MENU(
        "More options",
        "Export the note, select several messages, reorder them or clear the chat from this menu.",
        shape = RevealShape.Circle
    )
}

private val DEMO_TAG = Tag(id = 1, name = "Idea", color = 0xFF1E88E5.toInt())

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
    var showDone by remember { mutableStateOf(false) }
    var threadOpened by rememberSaveable { mutableStateOf(false) }
    val messages = remember {
        mutableStateListOf(
            Message(id = 1, chatId = 0, text = "Welcome! Every message you send lives in this note.", createdAt = 0)
        )
    }
    val steps = DemoStep.entries
    val step = steps[stepIndex]
    val inChat = step.ordinal >= DemoStep.INPUT.ordinal

    fun next() {
        waiting = false
        if (stepIndex < steps.lastIndex) stepIndex++ else showDone = true
    }

    // Spotlight the current step as soon as its target has been laid out.
    LaunchedEffect(stepIndex, waiting) {
        if (waiting) {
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
        if (stepIndex > 0 && !inChatBoundary(stepIndex)) stepIndex-- else onFinish()
    }

    RevealCanvas(revealCanvasState = canvasState, modifier = Modifier.fillMaxSize()) {
        Reveal(
            revealCanvasState = canvasState,
            revealState = revealState,
            modifier = Modifier.fillMaxSize(),
            onRevealableClick = { key ->
                val s = key as DemoStep
                when {
                    s == DemoStep.NOTE -> next()
                    s.interactive -> waiting = true
                    else -> next()
                }
            },
            onOverlayClick = { key ->
                val s = key as DemoStep
                if (s == DemoStep.NOTE) return@Reveal
                if (s.interactive) waiting = true else next()
            },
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
            if (inChat) {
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
                    }
                )
            } else {
                DemoList(revealState = revealState, onOpenNote = { if (step == DemoStep.NOTE) next() })
            }

            if (waiting) {
                Surface(
                    color = MaterialTheme.chatColors.primary,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 96.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp)) {
                        Text(
                            text = when (step) {
                                DemoStep.INPUT -> "Type a note and tap send"
                                else -> "Swipe the message to the right"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                        TextButton(onClick = { next() }) { Text("Skip", color = Color.White) }
                    }
                }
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

private fun inChatBoundary(index: Int) = index == DemoStep.INPUT.ordinal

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
                text = if (step.interactive) "Tap the highlighted area to try it" else "Tap anywhere to continue",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.chatColors.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoList(revealState: com.svenjacobs.reveal.RevealState, onOpenNote: () -> Unit) {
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
    onThread: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Welcome note", fontWeight = FontWeight.Medium) },
                navigationIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.padding(start = 12.dp)) },
                actions = {
                    Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    IconButton(
                        onClick = {},
                        modifier = Modifier.revealable(
                            key = DemoStep.MENU,
                            state = revealState,
                            shape = RevealShape.Circle,
                            padding = PaddingValues(0.dp)
                        )
                    ) { Icon(Icons.Filled.MoreVert, contentDescription = "More options") }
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
                            DemoStep.SWIPE,
                            DemoStep.ARROW,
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
