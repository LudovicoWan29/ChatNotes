package com.chatnotes.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.ui.graphics.vector.ImageVector
import com.chatnotes.app.data.FOLDER_EMOJI

/**
 * A chat's stored `emoji` string doubles as a lookup key for which monochrome
 * icon to draw instead of literal emoji glyphs. Kept as a key (not a new enum
 * column) so existing data needs no migration.
 */
data class ChatIconOption(val emoji: String, val icon: ImageVector)

val CHAT_ICON_OPTIONS = listOf(
    ChatIconOption("📝", Icons.Filled.EditNote),
    ChatIconOption("💡", Icons.Filled.Lightbulb),
    ChatIconOption("📌", Icons.Filled.PushPin),
    ChatIconOption("🛒", Icons.Filled.ShoppingCart),
    ChatIconOption("📚", Icons.Filled.Book),
    ChatIconOption("💪", Icons.Filled.FitnessCenter),
    ChatIconOption("🎯", Icons.Filled.TrackChanges),
    ChatIconOption("🍳", Icons.Filled.Restaurant)
)

private const val THREAD_EMOJI = "🧵"
private val THREAD_ICON = Icons.Filled.Forum
private val DEFAULT_ICON = Icons.Filled.EditNote

fun iconForEmoji(emoji: String): ImageVector = when (emoji) {
    THREAD_EMOJI -> THREAD_ICON
    FOLDER_EMOJI -> Icons.Filled.Folder
    else -> CHAT_ICON_OPTIONS.firstOrNull { it.emoji == emoji }?.icon ?: DEFAULT_ICON
}
