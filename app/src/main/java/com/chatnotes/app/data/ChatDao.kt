package com.chatnotes.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Query(
        """
        SELECT
            c.id AS id,
            c.title AS title,
            c.emoji AS emoji,
            c.colorSeed AS colorSeed,
            c.pinned AS pinned,
            c.createdAt AS createdAt,
            lastMsg.text AS lastMessageText,
            lastMsg.createdAt AS lastMessageAt,
            (SELECT COUNT(*) FROM messages WHERE chatId = c.id) AS messageCount
        FROM chats c
        LEFT JOIN messages lastMsg ON lastMsg.id = (
            SELECT id FROM messages WHERE chatId = c.id ORDER BY createdAt DESC, id DESC LIMIT 1
        )
        ORDER BY c.pinned DESC, COALESCE(lastMsg.createdAt, c.createdAt) DESC
        """
    )
    fun observeChatList(): Flow<List<ChatListItem>>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    fun observeChat(chatId: Long): Flow<Chat?>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun getChat(chatId: Long): Chat?

    @Query("SELECT * FROM chats ORDER BY pinned DESC, createdAt DESC")
    suspend fun getAllChats(): List<Chat>

    @Insert
    suspend fun insert(chat: Chat): Long

    @Update
    suspend fun update(chat: Chat)

    @Delete
    suspend fun delete(chat: Chat)

    @Query("UPDATE chats SET title = :title WHERE id = :chatId")
    suspend fun renameChat(chatId: Long, title: String)

    @Query("UPDATE chats SET pinned = :pinned WHERE id = :chatId")
    suspend fun setPinned(chatId: Long, pinned: Boolean)
}
