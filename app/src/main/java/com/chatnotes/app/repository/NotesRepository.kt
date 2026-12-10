package com.chatnotes.app.repository

import androidx.room.withTransaction
import com.chatnotes.app.backup.BackupChat
import com.chatnotes.app.backup.BackupFolder
import com.chatnotes.app.backup.BackupMessage
import com.chatnotes.app.backup.BackupPayload
import com.chatnotes.app.backup.BackupTableColumn
import com.chatnotes.app.backup.BackupTag
import com.chatnotes.app.data.AppDatabase
import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.ChatDao
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.ChatTagCrossRef
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.DEFAULT_TAGS
import com.chatnotes.app.data.FOLDER_EMOJI
import com.chatnotes.app.data.Folder
import com.chatnotes.app.data.FolderDao
import com.chatnotes.app.data.FolderListItem
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.MessageDao
import com.chatnotes.app.data.Tag
import com.chatnotes.app.data.TagDao
import com.chatnotes.app.data.TableColumn
import com.chatnotes.app.data.TableColumnDao
import com.chatnotes.app.data.TableColumnSpec
import com.chatnotes.app.data.TableColumnType
import com.chatnotes.app.data.ThreadSummary
import com.chatnotes.app.data.decodeTableRow
import com.chatnotes.app.data.tableRowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import com.chatnotes.app.export.ChatExport
import com.chatnotes.app.export.MessageExport

class NotesRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val tagDao: TagDao,
    private val tableColumnDao: TableColumnDao,
    private val folderDao: FolderDao,
    private val appDatabase: AppDatabase,
    private val defaultTagsSeeded: () -> Boolean = { false },
    private val markDefaultTagsSeeded: () -> Unit = {}
) {
    fun observeTableColumns(chatId: Long): Flow<List<TableColumn>> = tableColumnDao.observeColumnsForChat(chatId)

    suspend fun getTableColumns(chatId: Long): List<TableColumn> = tableColumnDao.getColumnsForChat(chatId)
    fun observeChatList(
        query: String,
        archived: Boolean = false,
        type: String? = null,
        folderId: Long? = null
    ): Flow<List<ChatListItem>> = chatDao.observeChatList(query, archived, type, folderId)

    fun observeFolderList(query: String): Flow<List<FolderListItem>> = folderDao.observeFolderList(query)

    fun observeFolders(): Flow<List<Folder>> = folderDao.observeFolders()

    fun observeFolder(folderId: Long): Flow<Folder?> = folderDao.observeFolder(folderId)

    suspend fun createFolder(title: String, emoji: String, colorSeed: Int, showInMainLists: Boolean = true): Long =
        folderDao.insert(
            Folder(
                title = title,
                emoji = emoji,
                colorSeed = colorSeed,
                createdAt = System.currentTimeMillis(),
                showInMainLists = showInMainLists
            )
        )

    suspend fun setFolderShowInMainLists(folderId: Long, show: Boolean) = folderDao.setShowInMainLists(folderId, show)

    suspend fun renameFolder(folderId: Long, title: String) = folderDao.rename(folderId, title)

    suspend fun setFolderPinned(folderId: Long, pinned: Boolean) = folderDao.setPinned(folderId, pinned)

    suspend fun moveChatToFolder(chatId: Long, folderId: Long?) = folderDao.setChatFolder(chatId, folderId)

    /** Deletes the folder; its notes are either deleted too or just removed from it. */
    suspend fun deleteFolder(folderId: Long, deleteNotes: Boolean) {
        appDatabase.withTransaction {
            val folder = folderDao.getFolder(folderId) ?: return@withTransaction
            if (deleteNotes) folderDao.deleteChatsInFolder(folderId) else folderDao.clearFolderForChats(folderId)
            folderDao.delete(folder)
        }
    }

    fun observeTags(): Flow<List<Tag>> = tagDao.observeTags()

    /** Number of chats carrying each tag, by tag id (tags with no chat are absent). */
    fun observeTagUsage(): Flow<Map<Long, Int>> = tagDao.observeTagUsage()
        .map { rows -> rows.associate { it.tagId to it.count } }

    fun observeChatTags(): Flow<Map<Long, List<Tag>>> = tagDao.observeChatTagRows()
        .map { rows -> rows.groupBy({ it.chatId }, { Tag(id = it.id, name = it.name, color = it.color) }) }

    suspend fun ensureDefaultTags() {
        // Seed only once, so tags the user deleted never come back.
        if (defaultTagsSeeded()) return
        if (tagDao.count() == 0) {
            DEFAULT_TAGS.forEach { (name, color) -> tagDao.insert(Tag(name = name, color = color)) }
        }
        markDefaultTagsSeeded()
    }

    /** Creates a tag; returns its id, or null when the name is blank or already used (case-insensitive). */
    suspend fun addTag(name: String, color: Int): Long? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        if (tagDao.getAllTags().any { it.name.equals(trimmed, ignoreCase = true) }) return null
        return tagDao.insert(Tag(name = trimmed, color = color))
    }

    /** Renames/recolors a tag; returns false when the name is blank or taken by another tag. */
    suspend fun updateTag(tagId: Long, name: String, color: Int): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        if (tagDao.getAllTags().any { it.id != tagId && it.name.equals(trimmed, ignoreCase = true) }) return false
        tagDao.updateTag(tagId, trimmed, color)
        return true
    }

    suspend fun deleteTag(tagId: Long) {
        appDatabase.withTransaction {
            tagDao.clearCrossRefsForTag(tagId)
            tagDao.deleteTag(tagId)
        }
    }

    suspend fun getTagIdsForChat(chatId: Long): List<Long> = tagDao.getTagIdsForChat(chatId)

    suspend fun setTagsForChat(chatId: Long, tagIds: List<Long>) {
        appDatabase.withTransaction {
            tagDao.clearTagsForChat(chatId)
            tagDao.insertCrossRefs(tagIds.map { ChatTagCrossRef(chatId = chatId, tagId = it) })
        }
    }

    fun observeChat(chatId: Long): Flow<Chat?> = chatDao.observeChat(chatId)

    fun observeMessages(chatId: Long): Flow<List<Message>> = messageDao.observeMessages(chatId)

    fun observeMessageTree(chatId: Long) = messageDao.observeMessageTree(chatId)

    fun observeThreadSummaries(chatId: Long): Flow<List<ThreadSummary>> = chatDao.observeThreadSummaries(chatId)

    suspend fun getChat(chatId: Long): Chat? = chatDao.getChat(chatId)

    suspend fun getAllChats(): List<Chat> = chatDao.getAllChats()

    suspend fun buildChatExport(chatId: Long): ChatExport? {
        val chat = chatDao.getChat(chatId) ?: return null
        return buildChatExportTree(chat)
    }

    suspend fun buildAllChatsExport(): List<ChatExport> {
        return chatDao.getTopLevelChats().map { buildChatExportTree(it) }
    }

    suspend fun buildChatsExport(chatIds: List<Long>): List<ChatExport> =
        chatIds.mapNotNull { chatDao.getChat(it) }.map { buildChatExportTree(it) }

    suspend fun buildChatsBackup(chatIds: List<Long>): BackupPayload {
        val folderTitles = folderDao.getAllFolders().associate { it.id to it.title }
        return BackupPayload(
            exportedAt = System.currentTimeMillis(),
            chats = chatIds.mapNotNull { chatDao.getChat(it) }.map { buildBackupChatTree(it, folderTitles) }
        )
    }

    suspend fun archiveChats(chatIds: List<Long>, archived: Boolean) =
        appDatabase.withTransaction { chatIds.forEach { chatDao.setArchived(it, archived) } }

    suspend fun deleteChats(chatIds: List<Long>) =
        appDatabase.withTransaction { chatIds.forEach { id -> chatDao.getChat(id)?.let { chatDao.delete(it) } } }

    private suspend fun buildChatExportTree(chat: Chat): ChatExport {
        val messages = messageDao.getMessages(chat.id)
        val messageExports = messages.map { message ->
            val threadChat = chatDao.getThreadForMessage(message.id)
            MessageExport(message, threadChat?.let { buildChatExportTree(it) })
        }
        val tableColumns = if (chat.type == ChatType.TABLE) tableColumnDao.getColumnsForChat(chat.id) else emptyList()
        return ChatExport(chat, messageExports, tableColumns)
    }

    suspend fun buildBackup(): BackupPayload {
        val folders = folderDao.getAllFolders()
        val folderTitleById = folders.associate { it.id to it.title }
        val chats = chatDao.getTopLevelChats().map { buildBackupChatTree(it, folderTitleById) }
        return BackupPayload(
            exportedAt = System.currentTimeMillis(),
            chats = chats,
            folders = folders.map { it.toBackup() }
        )
    }

    /** Backup of a single folder: the folder itself plus every note in it, archived ones included. */
    suspend fun buildFolderBackup(folderId: Long): BackupPayload? {
        val folder = folderDao.getFolder(folderId) ?: return null
        val titles = mapOf(folder.id to folder.title)
        val chats = chatDao.getTopLevelChats()
            .filter { it.folderId == folderId }
            .map { buildBackupChatTree(it, titles) }
        return BackupPayload(
            exportedAt = System.currentTimeMillis(),
            chats = chats,
            folders = listOf(folder.toBackup())
        )
    }

    private fun Folder.toBackup() =
        BackupFolder(title = title, emoji = emoji, colorSeed = colorSeed, createdAt = createdAt, pinned = pinned, showInMainLists = showInMainLists)

    suspend fun buildChatBackup(chatId: Long): BackupPayload? {
        val chat = chatDao.getChat(chatId) ?: return null
        val folderTitles = chat.folderId?.let { folderDao.getFolder(it) }?.let { mapOf(it.id to it.title) }.orEmpty()
        return BackupPayload(
            exportedAt = System.currentTimeMillis(),
            chats = listOf(buildBackupChatTree(chat, folderTitles))
        )
    }

    private suspend fun buildBackupChatTree(chat: Chat, folderTitleById: Map<Long, String> = emptyMap()): BackupChat {
        val messages = messageDao.getMessages(chat.id).map { message ->
            val threadChat = chatDao.getThreadForMessage(message.id)
            BackupMessage(
                text = message.text,
                createdAt = message.createdAt,
                editedAt = message.editedAt,
                thread = threadChat?.let { buildBackupChatTree(it) },
                checked = message.checked
            )
        }
        val tags = tagDao.getTagsForChat(chat.id).map { BackupTag(name = it.name, color = it.color) }
        val tableColumns = tableColumnDao.getColumnsForChat(chat.id)
            .map { BackupTableColumn(name = it.name, columnType = it.columnType) }
        return BackupChat(
            title = chat.title,
            emoji = chat.emoji,
            colorSeed = chat.colorSeed,
            createdAt = chat.createdAt,
            pinned = chat.pinned,
            messages = messages,
            type = chat.type,
            archived = chat.archived,
            tags = tags,
            tableColumns = tableColumns,
            folder = chat.folderId?.let { folderTitleById[it] }
        )
    }

    /**
     * Restores a backup. If [wipeExisting] is true, all current chats are deleted first and the
     * backup is restored in full. Otherwise, it's a merge: top-level chats from the backup are
     * skipped when a chat with the same title and type already exists, to avoid duplicates.
     */
    /** Merges a single-chat JSON export, a backup, or a Markdown note into the existing chats. Throws if unreadable. */
    suspend fun importChatContent(content: String, colorSeed: Int): RestoreResult {
        val payload = if (content.trimStart().startsWith("{")) {
            com.chatnotes.app.backup.BackupJson.decodeFromString<BackupPayload>(content)
        } else {
            val chat = com.chatnotes.app.backup.MarkdownImporter.parse(
                markdown = content,
                fallbackTitle = "Imported note",
                colorSeed = colorSeed,
                now = System.currentTimeMillis()
            ) ?: error("No messages found")
            BackupPayload(exportedAt = System.currentTimeMillis(), chats = listOf(chat))
        }
        return restoreBackup(payload, wipeExisting = false)
    }

    suspend fun restoreBackup(payload: BackupPayload, wipeExisting: Boolean): RestoreResult {
        return appDatabase.withTransaction {
            if (wipeExisting) {
                tagDao.clearAllCrossRefs()
                chatDao.deleteAllChats()
                folderDao.deleteAllFolders()
            }
            val folderIdByTitle = folderDao.getAllFolders()
                .associateTo(mutableMapOf()) { folderKey(it.title) to it.id }
            payload.folders.forEach { resolveFolderId(it.title, it, folderIdByTitle) }
            val tagIdByName = tagDao.getAllTags().associateTo(mutableMapOf()) { it.name to it.id }
            val existingKeys = if (wipeExisting) {
                mutableSetOf()
            } else {
                chatDao.getTopLevelChats().mapTo(mutableSetOf()) { duplicateKey(it.title, it.type) }
            }
            var imported = 0
            var skipped = 0
            payload.chats.forEach { backupChat ->
                val key = duplicateKey(backupChat.title, backupChat.type)
                if (key in existingKeys) {
                    skipped++
                } else {
                    val folderId = backupChat.folder?.takeIf { it.isNotBlank() }?.let { title ->
                        resolveFolderId(title, payload.folders.firstOrNull { folderKey(it.title) == folderKey(title) }, folderIdByTitle)
                    }
                    insertBackupChatTree(
                        backupChat,
                        parentChatId = null,
                        parentMessageId = null,
                        tagIdByName,
                        folderId = folderId
                    )
                    existingKeys += key
                    imported++
                }
            }
            RestoreResult(imported, skipped)
        }
    }

    private fun folderKey(title: String): String = title.trim().lowercase()

    /** Finds the folder with this title or creates it (from [source] when the backup describes it). */
    private suspend fun resolveFolderId(
        title: String,
        source: BackupFolder?,
        folderIdByTitle: MutableMap<String, Long>
    ): Long {
        folderIdByTitle[folderKey(title)]?.let { return it }
        val id = folderDao.insert(
            Folder(
                title = title.trim(),
                emoji = source?.emoji ?: FOLDER_EMOJI,
                colorSeed = source?.colorSeed ?: 0,
                createdAt = source?.createdAt ?: System.currentTimeMillis(),
                pinned = source?.pinned ?: false,
                showInMainLists = source?.showInMainLists ?: true
            )
        )
        folderIdByTitle[folderKey(title)] = id
        return id
    }

    private fun duplicateKey(title: String, type: String): String = "$type::${title.trim().lowercase()}"

    private suspend fun resolveTagId(backupTag: BackupTag, tagIdByName: MutableMap<String, Long>): Long {
        tagIdByName[backupTag.name]?.let { return it }
        val id = tagDao.insert(Tag(name = backupTag.name, color = backupTag.color))
        tagIdByName[backupTag.name] = id
        return id
    }

    private suspend fun insertBackupChatTree(
        backupChat: BackupChat,
        parentChatId: Long?,
        parentMessageId: Long?,
        tagIdByName: MutableMap<String, Long>,
        folderId: Long? = null
    ) {
        val chatId = chatDao.insert(
            Chat(
                title = backupChat.title,
                emoji = backupChat.emoji,
                colorSeed = backupChat.colorSeed,
                createdAt = backupChat.createdAt,
                pinned = backupChat.pinned,
                parentChatId = parentChatId,
                parentMessageId = parentMessageId,
                type = backupChat.type,
                archived = backupChat.archived,
                folderId = folderId
            )
        )
        if (backupChat.tags.isNotEmpty()) {
            val tagIds = backupChat.tags.map { resolveTagId(it, tagIdByName) }
            tagDao.insertCrossRefs(tagIds.map { ChatTagCrossRef(chatId = chatId, tagId = it) })
        }
        if (backupChat.tableColumns.isNotEmpty()) {
            tableColumnDao.insertAll(
                backupChat.tableColumns.mapIndexed { index, column ->
                    val resolvedType = if (column.columnType != TableColumnType.TEXT) {
                        column.columnType
                    } else if (column.isDate) {
                        TableColumnType.DATE
                    } else {
                        TableColumnType.TEXT
                    }
                    TableColumn(chatId = chatId, position = index, name = column.name, columnType = resolvedType)
                }
            )
        }
        backupChat.messages.forEach { backupMessage ->
            val messageId = messageDao.insert(
                Message(
                    chatId = chatId,
                    text = backupMessage.text,
                    createdAt = backupMessage.createdAt,
                    editedAt = backupMessage.editedAt,
                    checked = backupMessage.checked
                )
            )
            backupMessage.thread?.let { threadBackupChat ->
                insertBackupChatTree(threadBackupChat, parentChatId = chatId, parentMessageId = messageId, tagIdByName)
            }
        }
    }

    // Returns the initial chat that originated all the pathway to current chat
    private suspend fun getOriginChat(chat: Chat): Chat {
        var parentId = chat.parentChatId
        var origin_chat = chat
        while (parentId != null)
        {
            var last_chat = chatDao.getChat(parentId)
            parentId = last_chat?.parentChatId
            if (last_chat != null) origin_chat = last_chat
        }

        return origin_chat;
    }

    suspend fun getOriginChatTitle(chatId: Long): String? {
        val chat = chatDao.getChat(chatId) ?: return null
        if (chat.parentChatId == null) return null
        return getOriginChat(chat).title
    }

    suspend fun getMessages(chatId: Long): List<Message> = messageDao.getMessages(chatId)

    suspend fun createChat(
        title: String,
        emoji: String,
        colorSeed: Int,
        type: String = ChatType.NOTE,
        columns: List<TableColumnSpec> = emptyList(),
        folderId: Long? = null
    ): Long {
        return appDatabase.withTransaction {
            val chatId = chatDao.insert(
                Chat(
                    title = title,
                    emoji = emoji,
                    colorSeed = colorSeed,
                    createdAt = System.currentTimeMillis(),
                    type = type,
                    folderId = folderId
                )
            )
            if (columns.isNotEmpty()) {
                tableColumnDao.insertAll(
                    columns.mapIndexed { index, column ->
                        TableColumn(chatId = chatId, position = index, name = column.name, columnType = column.columnType)
                    }
                )
            }
            chatId
        }
    }

    suspend fun renameChat(chatId: Long, title: String) = chatDao.renameChat(chatId, title)

    suspend fun setPinned(chatId: Long, pinned: Boolean) = chatDao.setPinned(chatId, pinned)

    suspend fun updateDraft(chatId: Long, draft: String) = chatDao.updateDraft(chatId, draft)

    suspend fun setArchived(chatId: Long, archived: Boolean) = chatDao.setArchived(chatId, archived)

    fun observeArchivedCount(type: String? = null): Flow<Int> = chatDao.observeArchivedCount(type)

    suspend fun deleteChat(chat: Chat) = chatDao.delete(chat)

    suspend fun getOrCreateThread(parentChatId: Long, parentMessageId: Long, title: String): Long {
        chatDao.getThreadForMessage(parentMessageId)?.let { return it.id }

        val parentChat = chatDao.getChat(parentChatId)
        return chatDao.insert(
            Chat(
                title = title,
                emoji = parentChat?.emoji ?: "🧵",
                colorSeed = parentChat?.colorSeed ?: 0,
                createdAt = System.currentTimeMillis(),
                parentChatId = parentChatId,
                parentMessageId = parentMessageId,
                type = if (parentChat?.type == ChatType.TABLE) ChatType.NOTE else parentChat?.type ?: ChatType.NOTE
            )
        )
    }

    suspend fun sendMessage(chatId: Long, text: String) {
        val nextOrder = messageDao.getMaxSortOrder(chatId) + 1
        messageDao.insert(
            Message(
                chatId = chatId,
                text = text,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
    }

    suspend fun reorderMessages(messages: List<Message>) {
        val reordered = messages.mapIndexed { index, message -> message.copy(sortOrder = index.toLong()) }
        messageDao.updateAll(reordered)
    }

    suspend fun editMessage(message: Message, newText: String) {
        messageDao.update(
            message.copy(text = newText, editedAt = System.currentTimeMillis())
        )
        chatDao.getThreadForMessage(message.id)?.let { threadChat ->
            val parentChat = chatDao.getChat(message.chatId)
            val title = if (parentChat?.type == ChatType.TABLE) {
                tableRowPreview(decodeTableRow(newText))
            } else {
                newText.substringBefore('\n')
            }
            chatDao.renameChat(threadChat.id, title)
        }
    }

    suspend fun deleteMessage(message: Message) = messageDao.delete(message)

    /** Turns a plain note into a checklist: every message becomes an unchecked item, threads included. */
    suspend fun convertNoteToChecklist(chatId: Long): Unit = appDatabase.withTransaction {
        val chat = chatDao.getChat(chatId) ?: return@withTransaction
        if (chat.type != ChatType.NOTE) return@withTransaction
        chatDao.update(chat.copy(type = ChatType.CHECKLIST))
        messageDao.getMessages(chatId).forEach { message ->
            if (message.checked) messageDao.setChecked(message.id, false)
            chatDao.getThreadForMessage(message.id)?.let { convertNoteToChecklist(it.id) }
        }
    }

    suspend fun setMessageChecked(messageId: Long, checked: Boolean) = messageDao.setChecked(messageId, checked)

    /**
     * Checks or unchecks a checklist item. An item with a thread can only be checked once every
     * item in that thread is checked (nested threads are covered by the same rule, one level at a
     * time). Checking the last open item of a thread checks its parent too; unchecking an item
     * unchecks its parents. Returns false when the change was refused.
     */
    suspend fun trySetMessageChecked(messageId: Long, checked: Boolean): Boolean {
        if (checked) {
            val thread = chatDao.getThreadForMessage(messageId)
            if (thread != null && messageDao.getMessages(thread.id).any { !it.checked }) return false
        }
        appDatabase.withTransaction {
            messageDao.setChecked(messageId, checked)
            if (checked) checkCompletedAncestors(messageId) else uncheckAncestors(messageId)
        }
        return true
    }

    /**
     * Moves a message, together with its own thread, into the thread of another message of the same
     * chat (creating that thread if needed). Checklist ticks on both the old and the new parents are
     * brought back in line. Returns false when the move isn't possible.
     */
    suspend fun moveMessageIntoThread(messageId: Long, targetMessageId: Long): Boolean =
        appDatabase.withTransaction {
            val message = messageDao.getMessage(messageId) ?: return@withTransaction false
            val target = messageDao.getMessage(targetMessageId) ?: return@withTransaction false
            if (message.id == target.id || message.chatId != target.chatId) return@withTransaction false

            val oldChatId = message.chatId
            val threadId = getOrCreateThread(oldChatId, target.id, target.text.substringBefore('\n'))
            messageDao.moveToChat(message.id, threadId, messageDao.getMaxSortOrder(threadId) + 1)
            // The moved message's own thread (if any) travels with it; only its parent chat changes.
            chatDao.setThreadParentChat(message.id, threadId)

            if (message.checked) checkCompletedAncestors(message.id) else uncheckAncestors(message.id)
            checkParentIfThreadComplete(oldChatId)
            true
        }

    /**
     * Moves the given messages, each with its own thread, into a brand-new top-level chat of the same
     * type (table columns are copied). Returns the new chat's id, or null if nothing was moved.
     */
    suspend fun moveMessagesToNewChat(messageIds: Collection<Long>, name: String? = null): Long? =
        appDatabase.withTransaction {
            val messages = messageIds.mapNotNull { messageDao.getMessage(it) }
                .sortedWith(compareBy({ it.chatId }, { it.sortOrder }, { it.id }))
            val first = messages.firstOrNull() ?: return@withTransaction null
            val source = chatDao.getChat(first.chatId) ?: return@withTransaction null
            val title = if (source.type == ChatType.TABLE) {
                tableRowPreview(decodeTableRow(first.text))
            } else {
                first.text.substringBefore('\n')
            }.let { if (!name.isNullOrBlank()) name.trim() else it }.ifBlank { "New chat" }
            val columns = if (source.type == ChatType.TABLE) {
                tableColumnDao.getColumnsForChat(source.id).map { TableColumnSpec(it.name, it.columnType) }
            } else emptyList()
            val newChatId = createChat(
                title = title,
                emoji = source.emoji,
                colorSeed = source.colorSeed,
                type = source.type,
                columns = columns,
                folderId = source.folderId
            )
            messages.forEachIndexed { index, message ->
                val oldChatId = message.chatId
                messageDao.moveToChat(message.id, newChatId, index.toLong() + 1)
                // The message's own thread travels with it; only its parent chat changes.
                chatDao.setThreadParentChat(message.id, newChatId)
                checkParentIfThreadComplete(oldChatId)
            }
            newChatId
        }

    /** After an item left a thread, the remaining items may all be checked: then check the thread's owner too. */
    private suspend fun checkParentIfThreadComplete(chatId: Long) {
        val chat = chatDao.getChat(chatId) ?: return
        val parentMessageId = chat.parentMessageId ?: return
        if (chat.type != ChatType.CHECKLIST) return
        val remaining = messageDao.getMessages(chatId)
        if (remaining.isEmpty() || remaining.any { !it.checked }) return
        messageDao.setChecked(parentMessageId, true)
        checkCompletedAncestors(parentMessageId)
    }

    /** Checking the last open item of a thread also checks the item that owns the thread, and so on up. */
    private suspend fun checkCompletedAncestors(messageId: Long) {
        var current = messageDao.getMessage(messageId)
        while (current != null) {
            val chat = chatDao.getChat(current.chatId) ?: return
            val parentMessageId = chat.parentMessageId ?: return
            if (chat.type != ChatType.CHECKLIST || messageDao.getMessages(chat.id).any { !it.checked }) return
            messageDao.setChecked(parentMessageId, true)
            current = messageDao.getMessage(parentMessageId)
        }
    }

    /** Unchecking an item in a thread also unchecks the item that owns the thread, all the way up. */
    private suspend fun uncheckAncestors(messageId: Long) {
        var current = messageDao.getMessage(messageId)
        while (current != null) {
            val parentMessageId = chatDao.getChat(current.chatId)?.parentMessageId ?: return
            messageDao.setChecked(parentMessageId, false)
            current = messageDao.getMessage(parentMessageId)
        }
    }

    suspend fun clearMessages(chatId: Long) = messageDao.deleteAllForChat(chatId)

    suspend fun getMessage(messageId: Long): Message? = messageDao.getMessage(messageId)
}

data class RestoreResult(val imported: Int, val skipped: Int)

