package com.chatnotes.app.data

/** Folder row for the chat list screen, with the number of (non-archived) notes it holds and its latest activity. */
data class FolderListItem(
    val id: Long,
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val pinned: Boolean,
    val createdAt: Long,
    val showInMainLists: Boolean,
    val noteCount: Int,
    val lastActivityAt: Long?
)
