package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class Chat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val createdAt: Long,
    val pinned: Boolean = false,
    val parentChatId: Long? = null,
    val parentMessageId: Long? = null
)
