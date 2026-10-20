package com.chatnotes.app.repository

import com.chatnotes.app.data.Category
import com.chatnotes.app.data.CategoryDao
import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.ChatDao
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.DEFAULT_CATEGORIES
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.MessageDao
import com.chatnotes.app.data.ThreadSummary
import kotlinx.coroutines.flow.Flow

import com.chatnotes.app.export.ChatExport
import com.chatnotes.app.export.MessageExport

class NotesRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val categoryDao: CategoryDao
) {
    fun observeChatList(): Flow<List<ChatListItem>> = chatDao.observeChatList()

    fun observeCategories(): Flow<List<Category>> = categoryDao.observeCategories()

    suspend fun ensureDefaultCategories() {
        if (categoryDao.count() == 0) {
            DEFAULT_CATEGORIES.forEach { (name, emoji) ->
                categoryDao.insert(Category(name = name, emoji = emoji))
            }
        }
    }

    suspend fun addCategory(name: String, emoji: String): Category {
        val id = categoryDao.insert(Category(name = name, emoji = emoji))
        return Category(id = id, name = name, emoji = emoji)
    }

    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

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
        messageDao.insert(
            Message(
                chatId = chatId,
                text = text,
                createdAt = System.currentTimeMillis()
            )
        )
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

