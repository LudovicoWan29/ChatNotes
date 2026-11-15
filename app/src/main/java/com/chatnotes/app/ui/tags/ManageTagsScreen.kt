package com.chatnotes.app.ui.tags

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.chatnotes.app.data.Tag
import com.chatnotes.app.ui.components.EditTagDialog
import com.chatnotes.app.ui.components.PickerTagChip
import com.chatnotes.app.ui.theme.chatColors

/** Full-page tag management: one row per tag (chip + number of notes using it); tap a row to edit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTagsScreen(viewModel: ManageTagsViewModel, onBack: () -> Unit) {
    val tags by viewModel.tags.collectAsState()
    val usage by viewModel.usage.collectAsState()
    var editing by remember { mutableStateOf<Tag?>(null) }
    var creating by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage tags") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { creating = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "New tag")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.chatColors.topBar,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (tags.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No tags yet", color = MaterialTheme.chatColors.secondaryText)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(tags, key = { it.id }) { tag ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editing = tag }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            PickerTagChip(tag, onClick = { editing = tag })
                        }
                        Text(
                            text = (usage[tag.id] ?: 0).let { "$it ${if (it == 1) "note" else "notes"}" },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.chatColors.secondaryText
                        )
                    }
                }
            }
        }
    }

    if (creating) {
        EditTagDialog(
            tag = null,
            existing = tags,
            onSave = { name, color -> viewModel.addTag(name, color); creating = false },
            onDelete = null,
            onDismiss = { creating = false }
        )
    }
    editing?.let { tag ->
        EditTagDialog(
            tag = tag,
            existing = tags,
            onSave = { name, color -> viewModel.updateTag(tag.id, name, color); editing = null },
            onDelete = { viewModel.deleteTag(tag.id); editing = null },
            onDismiss = { editing = null }
        )
    }
}
