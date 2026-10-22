package com.chatnotes.app.repository

import androidx.room.withTransaction
import com.chatnotes.app.backup.BackupChat
import com.chatnotes.app.backup.BackupMessage
import com.chatnotes.app.backup.BackupPayload
import com.chatnotes.app.data.AppDatabase
import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.ChatDao
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.ChatTagCrossRef
import com.chatnotes.app.data.DEFAULT_TAGS
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.MessageDao
import com.chatnotes.app.data.Tag
import com.chatnotes.app.data.TagDao
import com.chatnotes.app.data.ThreadSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import com.chatnotes.app.export.ChatExport
import com.chatnotes.app.export.MessageExport

class NotesRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val tagDao: TagDao,
    private val appDatabase: AppDatabase
) {
    fun observeChatList(query: String): Flow<List<ChatListItem>> = chatDao.observeChatList(query)

    fun observeTags(): Flow<List<Tag>> = tagDao.observeTags()

    fun observeChatTags(): Flow<Map<Long, List<Tag>>> = tagDao.observeChatTagRows()
        .map { rows -> rows.groupBy({ it.chatId }, { Tag(id = it.id, name = it.name, color = it.color) }) }

    suspend fun ensureDefaultTags() {
        if (tagDao.count() == 0) {
            DEFAULT_TAGS.forEach { (name, color) -> tagDao.insert(Tag(name = name, color = color)) }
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

    private suspend fun buildChatExportTree(chat: Chat): ChatExport {
        val messages = messageDao.getMessages(chat.id)
        val messageExports = messages.map { message ->
            val threadChat = chatDao.getThreadForMessage(message.id)
            MessageExport(message, threadChat?.let { buildChatExportTree(it) })
        }
        return ChatExport(chat, messageExports)
    }

    suspend fun buildBackup(): BackupPayload {
        val chats = chatDao.getTopLevelChats().map { buildBackupChatTree(it) }
        return BackupPayload(exportedAt = System.currentTimeMillis(), chats = chats)
    }

    private suspend fun buildBackupChatTree(chat: Chat): BackupChat {
        val messages = messageDao.getMessages(chat.id).map { message ->
            val threadChat = chatDao.getThreadForMessage(message.id)
            BackupMessage(
                text = message.text,
                createdAt = message.createdAt,
                editedAt = message.editedAt,
                thread = threadChat?.let { buildBackupChatTree(it) }
            )
        }
        return BackupChat(
            title = chat.title,
            emoji = chat.emoji,
            colorSeed = chat.colorSeed,
            createdAt = chat.createdAt,
            pinned = chat.pinned,
            messages = messages
        )
    }

    /** Merge-only restore: everything in the payload is added as new, nothing existing is touched or removed. */
    suspend fun restoreBackup(payload: BackupPayload) {
        appDatabase.withTransaction {
            payload.chats.forEach { backupChat ->
                insertBackupChatTree(backupChat, parentChatId = null, parentMessageId = null)
            }
        }
    }

    private suspend fun insertBackupChatTree(backupChat: BackupChat, parentChatId: Long?, parentMessageId: Long?) {
        val chatId = chatDao.insert(
            Chat(
                title = backupChat.title,
                emoji = backupChat.emoji,
                colorSeed = backupChat.colorSeed,
                createdAt = backupChat.createdAt,
                pinned = backupChat.pinned,
                parentChatId = parentChatId,
                parentMessageId = parentMessageId
            )
        )
        backupChat.messages.forEach { backupMessage ->
            val messageId = messageDao.insert(
                Message(
                    chatId = chatId,
                    text = backupMessage.text,
                    createdAt = backupMessage.createdAt,
                    editedAt = backupMessage.editedAt
                )
            )
            backupMessage.thread?.let { threadBackupChat ->
                insertBackupChatTree(threadBackupChat, parentChatId = chatId, parentMessageId = messageId)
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

    suspend fun createChat(title: String, emoji: String, colorSeed: Int): Long {
        return chatDao.insert(
            Chat(
                title = title,
                emoji = emoji,
                colorSeed = colorSeed,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun renameChat(chatId: Long, title: String) = chatDao.renameChat(chatId, title)

    suspend fun setPinned(chatId: Long, pinned: Boolean) = chatDao.setPinned(chatId, pinned)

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
                parentMessageId = parentMessageId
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
    }

    suspend fun deleteMessage(message: Message) = messageDao.delete(message)

    suspend fun clearMessages(chatId: Long) = messageDao.deleteAllForChat(chatId)

    suspend fun getMessage(messageId: Long): Message? = messageDao.getMessage(messageId)
}

