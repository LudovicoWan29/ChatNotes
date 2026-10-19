package com.chatnotes.app.data

/**
 * Chat row for the chat list screen, enriched with a preview of the last message.
 * Produced by a raw join query rather than a Room relation, since it needs
 * aggregate/last-row data from the messages table.
 */
data class ChatListItem(
    val id: Long,
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val pinned: Boolean,
    val createdAt: Long,
    val lastMessageText: String?,
    val lastMessageAt: Long?,
    val messageCount: Int
)
