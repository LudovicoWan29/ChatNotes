package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "chats", indices = [Index("folderId")])
data class Chat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val createdAt: Long,
    val pinned: Boolean = false,
    val parentChatId: Long? = null,
    val parentMessageId: Long? = null,
    val draftText: String = "",
    val archived: Boolean = false,
    val type: String = ChatType.NOTE,
    /** Null = root list. Only meaningful on top-level chats (threads are never in a folder). */
    val folderId: Long? = null
)
