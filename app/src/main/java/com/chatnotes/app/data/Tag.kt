package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Int
)

const val MAX_TAGS_PER_CHAT = 3

val DEFAULT_TAGS = listOf(
    "Important" to 0xFFE53935.toInt(),
    "Idea" to 0xFF1E88E5.toInt(),
    "Personal" to 0xFF43A047.toInt()
)
