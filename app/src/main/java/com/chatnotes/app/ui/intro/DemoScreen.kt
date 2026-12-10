package com.chatnotes.app.ui.intro

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chatnotes.app.ui.components.ChatAvatar
import com.chatnotes.app.ui.components.ThreadContextBanner
import com.chatnotes.app.ui.theme.chatColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Welcome page + the 3 demo pages. */
private const val TOTAL_STEPS = 5

/** Small progress dots; [current] 0 is the welcome page. */
@Composable
fun StepDots(current: Int, modifier: Modifier = Modifier, total: Int = TOTAL_STEPS) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { i ->
            Box(
                modifier = Modifier
                    .size(if (i == current) 10.dp else 8.dp)
                    .background(
                        if (i == current) MaterialTheme.chatColors.primary else MaterialTheme.chatColors.secondaryText.copy(alpha = 0.35f),
                        CircleShape
                    )
            )
        }
    }
}

private class DemoPage(val title: String, val text: String)

private val PAGES = listOf(
    DemoPage("Your lists", "Folders, notes, checklists and tables, one tab each. Tap + to create one."),
    DemoPage("Write a note", "Type a line and send it: it becomes a message."),
    DemoPage("Threads", "Swipe a message to the right to open its thread, a side conversation kept with it."),
    DemoPage("Checklists", "Tick items off. The top-bar button switches how threads show: nested, flat or separate.")
)

/**
 * A short, hands-off tour: three self-playing slides (the welcome page is step 0). Nothing in a
 * slide reacts to touch; the user only moves between slides.
 */
@Composable
fun DemoScreen(onBack: () -> Unit, onFinish: () -> Unit) {
    val pagerState = rememberPagerState { PAGES.size }
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage

    fun goTo(target: Int) {
        scope.launch { pagerState.animateScrollToPage(target) }
    }

    BackHandler { if (page > 0) goTo(page - 1) else onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onFinish) { Text("Skip", color = MaterialTheme.chatColors.secondaryText) }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            val active = pagerState.currentPage == index
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, MaterialTheme.chatColors.secondaryText.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (index) {
                        0 -> ListsSlide(active)
                        1 -> WriteSlide(active)
                        2 -> ThreadSlide(active)
                        else -> ChecklistSlide(active)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    PAGES[index].title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.chatColors.primaryText,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    PAGES[index].text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.chatColors.secondaryText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        StepDots(current = page + 1, modifier = Modifier.align(Alignment.CenterHorizontally))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { if (page > 0) goTo(page - 1) else onBack() }) {
                Text("Back", color = MaterialTheme.chatColors.secondaryText)
            }
            Button(
                onClick = { if (page < PAGES.lastIndex) goTo(page + 1) else onFinish() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.chatColors.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text(if (page < PAGES.lastIndex) "Next" else "Start") }
        }
    }
}

// ---- Mock pieces (never clickable) -------------------------------------------------------------

@Composable
private fun MockTopBar(title: String, back: Boolean = false, action: ImageVector? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.chatColors.topBar)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(title, color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (action != null) {
            Crossfade(targetState = action, label = "action") {
                Icon(it, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun MockBubble(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(MaterialTheme.chatColors.bubbleOutgoing, RoundedCornerShape(12.dp, 2.dp, 12.dp, 12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) { Text(text, color = MaterialTheme.chatColors.primaryText) }
}

@Composable
private fun MockInput(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(22.dp))
            .padding(start = 16.dp, end = 8.dp)
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (text.isEmpty()) {
            Text("Write a note…", color = MaterialTheme.chatColors.placeholder, modifier = Modifier.weight(1f))
        } else {
            Text(text, color = MaterialTheme.chatColors.primaryText, maxLines = 1, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = MaterialTheme.chatColors.primary)
        }
    }
}

// ---- Slide 1: the lists ------------------------------------------------------------------------

private class MockRow(val emoji: String, val title: String, val seed: Int)

private val TAB_ROWS = listOf(
    listOf(MockRow("📁", "Home", 1), MockRow("📁", "Work", 4)),
    listOf(MockRow("📝", "Weekend trip", 2), MockRow("💡", "Ideas", 5), MockRow("🎬", "Films to watch", 7)),
    listOf(MockRow("🛒", "Groceries", 3), MockRow("✅", "Packing list", 6)),
    listOf(MockRow("📊", "Expenses", 0), MockRow("📚", "Books", 8))
)
private val TAB_ICONS: List<ImageVector> = listOf(
    Icons.Filled.Folder, Icons.AutoMirrored.Filled.Chat, Icons.Filled.CheckBox, Icons.Filled.TableChart
)

@Composable
private fun ListsSlide(active: Boolean) {
    var tab by remember { mutableIntStateOf(1) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            for (t in listOf(1, 0, 2, 3)) {
                tab = t
                delay(1400)
            }
        }
    }
    val pulse by rememberInfiniteTransition(label = "fab").animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "fabScale"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        MockTopBar("Chat Notes")
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Crossfade(targetState = tab, label = "rows") { t ->
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    TAB_ROWS[t].forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChatAvatar(emoji = row.emoji, colorSeed = row.seed, size = 40.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(row.title, color = MaterialTheme.chatColors.primaryText, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .scale(pulse)
                    .size(48.dp)
                    .background(MaterialTheme.chatColors.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary) }
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TAB_ICONS.forEachIndexed { i, icon ->
                val selected = i == tab
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (selected) MaterialTheme.chatColors.primary.copy(alpha = 0.18f) else Color.Transparent,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.chatColors.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ---- Slide 2: write a note ---------------------------------------------------------------------

@Composable
private fun WriteSlide(active: Boolean) {
    var typed by remember { mutableStateOf("") }
    val sent = remember { mutableStateListOf<String>() }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        val lines = listOf("Buy flowers for Sunday", "Call the dentist")
        while (true) {
            sent.clear()
            typed = ""
            delay(700)
            for (line in lines) {
                for (c in line) {
                    typed += c
                    delay(55)
                }
                delay(450)
                sent.add(line)
                typed = ""
                delay(800)
            }
            delay(1800)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MockTopBar("Weekend", back = true)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sent.forEach { MockBubble(it) }
        }
        MockInput(typed)
    }
}

// ---- Slide 3: threads --------------------------------------------------------------------------

@Composable
private fun ThreadSlide(active: Boolean) {
    val swipe = remember { Animatable(0f) }
    var inThread by remember { mutableStateOf(false) }
    var replied by remember { mutableStateOf(false) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            inThread = false
            replied = false
            swipe.snapTo(0f)
            delay(1000)
            swipe.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            delay(300)
            inThread = true
            swipe.snapTo(0f)
            delay(900)
            replied = true
            delay(2600)
        }
    }

    Crossfade(targetState = inThread, label = "view", modifier = Modifier.fillMaxSize()) { thread ->
        Column(modifier = Modifier.fillMaxSize()) {
            MockTopBar("Weekend", back = true)
            if (!thread) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
                    // The reply arrow revealed behind the bubble, like the real swipe action.
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 8.dp)
                            .size(32.dp)
                            .background(MaterialTheme.chatColors.bubbleIncoming.copy(alpha = swipe.value), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.chatColors.primary.copy(alpha = swipe.value),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    MockBubble(
                        "Buy flowers for Sunday",
                        modifier = Modifier.align(Alignment.CenterStart).offset(x = (swipe.value * 56).dp)
                    )
                }
            } else {
                ThreadContextBanner(parentMessageText = "Buy flowers for Sunday")
                Column(modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
                    AnimatedVisibility(visible = replied) { MockBubble("Roses or tulips?") }
                }
            }
            MockInput("")
        }
    }
}

// ---- Slide 4: checklists and thread modes ------------------------------------------------------

private enum class ListMode(val label: String, val icon: ImageVector) {
    NESTED("Nested: threads below their item", Icons.Filled.UnfoldMore),
    FLAT("Flat: everything together", Icons.AutoMirrored.Filled.ViewList),
    SEPARATE("Separate: threads in their own view", Icons.Filled.AccountTree)
}

@Composable
private fun MockCheckItem(text: String, checked: Boolean, indent: Int = 0, caption: String? = null, arrow: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = (12 + 22 * indent).dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (checked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
            contentDescription = null,
            tint = if (checked) MaterialTheme.chatColors.primary else MaterialTheme.chatColors.secondaryText
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text,
                color = if (checked) MaterialTheme.chatColors.secondaryText else MaterialTheme.chatColors.primaryText,
                textDecoration = if (checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
            )
            if (caption != null) {
                Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.chatColors.secondaryText)
            }
        }
        if (arrow) {
            Text("2", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.chatColors.secondaryText)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.chatColors.secondaryText, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ChecklistSlide(active: Boolean) {
    var mode by remember { mutableStateOf(ListMode.NESTED) }
    var charger by remember { mutableStateOf(false) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            mode = ListMode.NESTED
            charger = false
            delay(1200)
            charger = true
            delay(1600)
            mode = ListMode.FLAT
            delay(2600)
            mode = ListMode.SEPARATE
            delay(2600)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MockTopBar("Packing", back = true, action = mode.icon)
        Crossfade(targetState = mode, modifier = Modifier.weight(1f).fillMaxWidth(), label = "mode") { m ->
            Column(modifier = Modifier.padding(top = 8.dp)) {
                when (m) {
                    ListMode.NESTED -> {
                        MockCheckItem("Passport", false)
                        MockCheckItem("Photocopy", true, indent = 1)
                        MockCheckItem("Keep in the bag", false, indent = 1)
                        MockCheckItem("Charger", charger)
                    }
                    ListMode.FLAT -> {
                        MockCheckItem("Passport", false)
                        MockCheckItem("Photocopy", true, caption = "↳ Passport")
                        MockCheckItem("Keep in the bag", false, caption = "↳ Passport")
                        MockCheckItem("Charger", true)
                    }
                    ListMode.SEPARATE -> {
                        MockCheckItem("Passport", false, arrow = true)
                        MockCheckItem("Charger", true)
                    }
                }
            }
        }
        Text(
            mode.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.chatColors.primary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )
    }
}
