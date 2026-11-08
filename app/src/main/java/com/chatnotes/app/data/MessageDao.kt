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
