package com.chatnotes.app.data

/**
 * Chat row for the chat list screen, enriched with the timestamp of the most
 * recent activity (a new message, or an edit to an existing one) in that chat.
 */
data class ChatListItem(
    val id: Long,
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val pinned: Boolean,
    val createdAt: Long,
    val folderId: Long?,
    val lastActivityAt: Long?
)
