package com.chatnotes.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.chatnotes.app.data.TableColumn
import com.chatnotes.app.data.TableColumnType
import com.chatnotes.app.data.TableSort
import com.chatnotes.app.data.starsText
import com.chatnotes.app.ui.theme.chatColors

/** A row of column name headers for a table-type chat, styled like the chat's own top bar. */
@Composable
fun TableHeaderRow(
    columns: List<TableColumn>,
    sort: TableSort?,
    onSortClick: (columnIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.chatColors.bubbleOutgoing)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        columns.forEachIndexed { index, column ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSortClick(index) }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val headerIcon = when (column.columnType) {
                    TableColumnType.DATE -> Icons.Filled.CalendarMonth
                    TableColumnType.STARS -> Icons.Filled.Star
                    else -> null
                }
                if (headerIcon != null) {
                    Icon(
                        imageVector = headerIcon,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = column.name,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (sort?.columnIndex == index) {
                    Icon(
                        imageVector = if (sort.descending) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                        contentDescription = if (sort.descending) "Sorted descending" else "Sorted ascending",
                        modifier = Modifier.padding(start = 4.dp).size(14.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

/** One data row of a table-type chat: one cell per column, tap to edit, long-press for more actions. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TableDataRow(
    cells: List<String>,
    columns: List<TableColumn>,
    hasThread: Boolean,
    onEdit: () -> Unit,
    onOpenThread: () -> Unit,
    onDelete: () -> Unit,
    /** Adds the row to the selection (or removes it, if already selected). */
    onSelect: () -> Unit = {},
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onSelectToggle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.background(
            if (selected) MaterialTheme.chatColors.primary.copy(alpha = 0.22f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onEdit, onLongClick = { menuExpanded = true })
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            columns.forEachIndexed { index, column ->
                val rawValue = cells.getOrElse(index) { "" }
                val text = if (column.columnType == TableColumnType.STARS) {
                    starsText(rawValue.toIntOrNull() ?: 0)
                } else {
                    rawValue
                }
                Text(
                    text = text,
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    color = MaterialTheme.chatColors.primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasThread) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open thread",
                    tint = MaterialTheme.chatColors.secondaryText,
                    modifier = Modifier.size(18.dp).clickable(onClick = onOpenThread)
                )
            }
        }

        if (selectionMode) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .combinedClickable(onClick = onSelectToggle, onLongClick = { menuExpanded = true })
            )
        }

        AppDropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
                text = { Text(if (selected) "Deselect" else "Select", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onSelect() }
            )
            DropdownMenuItem(
                text = { Text("Edit", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onEdit() }
            )
            DropdownMenuItem(
                text = { Text("Reply in thread", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onOpenThread() }
            )
            DropdownMenuItem(
                text = { Text("Delete", color = MaterialTheme.chatColors.primaryText) },
                onClick = { menuExpanded = false; onDelete() }
            )
        }
    }
}
