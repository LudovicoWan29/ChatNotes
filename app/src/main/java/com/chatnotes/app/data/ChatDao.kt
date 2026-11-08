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
        WITH RECURSIVE descendant_chats(root_id, chat_id) AS (
            SELECT id, id FROM chats WHERE parentMessageId IS NULL
            UNION ALL
            SELECT dc.root_id, c.id
            FROM chats c
            JOIN descendant_chats dc ON c.parentChatId = dc.chat_id
        )
        SELECT
            c.id AS id,
            c.title AS title,
            c.emoji AS emoji,
            c.colorSeed AS colorSeed,
            c.pinned AS pinned,
            c.createdAt AS createdAt,
            c.folderId AS folderId,
            lastActivity.lastActivityAt AS lastActivityAt
        FROM chats c
        LEFT JOIN (
            SELECT chatId, MAX(COALESCE(editedAt, createdAt)) AS lastActivityAt
            FROM messages
            GROUP BY chatId
        ) lastActivity ON lastActivity.chatId = c.id
        WHERE c.parentMessageId IS NULL
          AND c.id IN (
              SELECT DISTINCT dc.root_id
              FROM descendant_chats dc
              JOIN chats c2 ON c2.id = dc.chat_id
              LEFT JOIN messages m ON m.chatId = dc.chat_id
              WHERE c2.title LIKE '%' || :query || '%'
                 OR m.text LIKE '%' || :query || '%'
          )
          AND c.archived = :archived
          AND (:type IS NULL OR c.type = :type)
          AND (
              :archived = 1
              OR (:folderId IS NOT NULL AND c.folderId = :folderId)
              OR (
                  :folderId IS NULL AND (
                      c.folderId IS NULL
                      OR :query <> ''
                      OR COALESCE((SELECT f.showInMainLists FROM folders f WHERE f.id = c.folderId), 1) = 1
                  )
              )
          )
        ORDER BY c.pinned DESC, COALESCE(lastActivity.lastActivityAt, c.createdAt) DESC
        """
    )
    fun observeChatList(
        query: String,
        archived: Boolean = false,
        type: String? = null,
        folderId: Long? = null
    ): Flow<List<ChatListItem>>

    @Query("SELECT COUNT(*) FROM chats WHERE archived = 1 AND parentMessageId IS NULL AND (:type IS NULL OR type = :type)")
    fun observeArchivedCount(type: String? = null): Flow<Int>

    @Query("SELECT * FROM chats WHERE parentMessageId = :messageId LIMIT 1")
    suspend fun getThreadForMessage(messageId: Long): Chat?

    @Query(
        """
    SELECT t.parentMessageId AS messageId, COUNT(tm.id) AS replyCount
    FROM chats t
    LEFT JOIN messages tm ON tm.chatId = t.id
    WHERE t.parentChatId = :chatId AND t.parentMessageId IS NOT NULL
    GROUP BY t.id
    """
    )
    fun observeThreadSummaries(chatId: Long): Flow<List<ThreadSummary>>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    fun observeChat(chatId: Long): Flow<Chat?>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun getChat(chatId: Long): Chat?

    @Query("SELECT * FROM chats WHERE parentMessageId IS NULL ORDER BY pinned DESC, createdAt DESC")
    suspend fun getTopLevelChats(): List<Chat>

    @Query("SELECT * FROM chats ORDER BY pinned DESC, createdAt DESC")
    suspend fun getAllChats(): List<Chat>

    @Insert
    suspend fun insert(chat: Chat): Long

    @Update
    suspend fun update(chat: Chat)

    @Delete
    suspend fun delete(chat: Chat)

    /** Re-parents the thread chat of [messageId] after that message moved to another chat. */
    @Query("UPDATE chats SET parentChatId = :parentChatId WHERE parentMessageId = :messageId")
    suspend fun setThreadParentChat(messageId: Long, parentChatId: Long)

    @Query("UPDATE chats SET title = :title WHERE id = :chatId")
    suspend fun renameChat(chatId: Long, title: String)

    @Query("UPDATE chats SET pinned = :pinned WHERE id = :chatId")
    suspend fun setPinned(chatId: Long, pinned: Boolean)

    @Query("UPDATE chats SET draftText = :draft WHERE id = :chatId")
    suspend fun updateDraft(chatId: Long, draft: String)

    @Query("UPDATE chats SET archived = :archived WHERE id = :chatId")
    suspend fun setArchived(chatId: Long, archived: Boolean)

    @Query("DELETE FROM chats")
    suspend fun deleteAllChats()
}
