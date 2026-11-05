package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Folders always use this fixed icon key; it is deliberately not part of the note icon options. */
const val FOLDER_EMOJI = "📁"

/** A single-level collection of chats. A chat belongs to at most one folder (see [Chat.folderId]). */
@Entity(tableName = "folders")
data class Folder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val createdAt: Long,
    val pinned: Boolean = false,
    /** When false, this folder's notes are left out of the main lists (search still finds them). */
    val showInMainLists: Boolean = true
)
