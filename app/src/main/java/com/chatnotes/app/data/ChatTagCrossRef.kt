package com.chatnotes.app.data

import androidx.room.Entity

@Entity(tableName = "chat_tag_cross_ref", primaryKeys = ["chatId", "tagId"])
data class ChatTagCrossRef(
    val chatId: Long,
    val tagId: Long
)
