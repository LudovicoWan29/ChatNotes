package com.chatnotes.app.repository

import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.ChatDao
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.MessageDao
import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao
) {
    fun observeChatList(): Flow<List<ChatListItem>> = chatDao.observeChatList()

    fun observeChat(chatId: Long): Flow<Chat?> = chatDao.observeChat(chatId)

    fun observeMessages(chatId: Long): Flow<List<Message>> = messageDao.observeMessages(chatId)

    suspend fun getChat(chatId: Long): Chat? = chatDao.getChat(chatId)

    suspend fun getAllChats(): List<Chat> = chatDao.getAllChats()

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
}
