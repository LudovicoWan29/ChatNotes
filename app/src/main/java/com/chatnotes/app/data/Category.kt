package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val emoji: String
)

val DEFAULT_CATEGORIES = listOf(
    "Notes" to "📝",
    "Idea" to "💡",
    "Pin" to "📌",
    "Shopping" to "🛒",
    "Books" to "📚",
    "Fitness" to "💪",
    "Goal" to "🎯",
    "Cooking" to "🍳"
)
