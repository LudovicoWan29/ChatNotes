package com.chatnotes.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY sortOrder ASC, id ASC")
    fun observeMessages(chatId: Long): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY sortOrder ASC, id ASC")
    suspend fun getMessages(chatId: Long): List<Message>

    /** Messages of a chat and of all its nested threads, each with the message its chat is a thread of. */
    @Query(
        """
        WITH RECURSIVE tree(id) AS (
            SELECT :chatId
            UNION ALL
            SELECT c.id FROM chats c
            JOIN messages pm ON c.parentMessageId = pm.id
            JOIN tree t ON pm.chatId = t.id
        )
        SELECT m.*, c.parentMessageId AS threadOwnerId
        FROM messages m JOIN chats c ON c.id = m.chatId
        WHERE m.chatId IN (SELECT id FROM tree)
        ORDER BY m.sortOrder ASC, m.id ASC
        """
    )
    fun observeMessageTree(chatId: Long): Flow<List<MessageNode>>

    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessage(messageId: Long): Message?

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM messages WHERE chatId = :chatId")
    suspend fun getMaxSortOrder(chatId: Long): Long

    @Insert
    suspend fun insert(message: Message): Long

    @Update
    suspend fun update(message: Message)

    @Update
    suspend fun updateAll(messages: List<Message>)

    @Delete
    suspend fun delete(message: Message)

    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun deleteAllForChat(chatId: Long)

    @Query("UPDATE messages SET chatId = :chatId, sortOrder = :sortOrder WHERE id = :messageId")
    suspend fun moveToChat(messageId: Long, chatId: Long, sortOrder: Long)

    @Query("UPDATE messages SET checked = :checked WHERE id = :messageId")
    suspend fun setChecked(messageId: Long, checked: Boolean)
}


data class MessageNode(
    @androidx.room.Embedded val message: Message,
    val threadOwnerId: Long?
)
