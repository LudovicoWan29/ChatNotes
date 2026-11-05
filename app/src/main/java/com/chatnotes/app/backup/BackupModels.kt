package com.chatnotes.app.backup

import com.chatnotes.app.data.TableColumnType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Backup/restore payload. Deliberately mirrors the chat->messages->(optional
 * nested thread-chat) tree shape used for Markdown/Text export, rather than
 * flat tables with raw database IDs: restoring a tree top-down means a
 * chat/message's freshly-assigned ID is always already known before it's
 * needed by its children, so no ID-remapping pass is required. No `id`
 * fields anywhere here - those are a Room implementation detail, not data.
 */
@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long,
    val chats: List<BackupChat>,
    /** Listed separately so empty folders (and folder pin/creation data) survive a round trip. */
    val folders: List<BackupFolder> = emptyList()
)

@Serializable
data class BackupChat(
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val createdAt: Long,
    val pinned: Boolean,
    val messages: List<BackupMessage>,
    val type: String = "NOTE",
    val archived: Boolean = false,
    val tags: List<BackupTag> = emptyList(),
    val tableColumns: List<BackupTableColumn> = emptyList(),
    /** Title of the folder this (top-level) chat lives in; folders are matched by title on restore. */
    val folder: String? = null
)

@Serializable
data class BackupFolder(
    val title: String,
    val emoji: String,
    val colorSeed: Int,
    val createdAt: Long,
    val pinned: Boolean = false,
    val showInMainLists: Boolean = true
)

@Serializable
data class BackupMessage(
    val text: String,
    val createdAt: Long,
    val editedAt: Long?,
    val thread: BackupChat?,
    val checked: Boolean = false
)

@Serializable
data class BackupTag(
    val name: String,
    val color: Int
)

@Serializable
data class BackupTableColumn(
    val name: String,
    val columnType: String = TableColumnType.TEXT,
    /** Legacy field from backups taken before column types beyond "date" existed. */
    val isDate: Boolean = false
)

/** ignoreUnknownKeys so a backup taken by a newer/older app version doesn't crash on restore. */
val BackupJson = Json { ignoreUnknownKeys = true }
