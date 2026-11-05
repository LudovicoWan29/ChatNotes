package com.chatnotes.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {

    /**
     * Folders for the root list. With a non-blank [query], only folders containing a
     * matching note (title or message text, threads included) are returned.
     */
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
            f.id AS id,
            f.title AS title,
            f.emoji AS emoji,
            f.colorSeed AS colorSeed,
            f.pinned AS pinned,
            f.showInMainLists AS showInMainLists,
            f.createdAt AS createdAt,
            (SELECT COUNT(*) FROM chats c
                WHERE c.folderId = f.id AND c.parentMessageId IS NULL AND c.archived = 0) AS noteCount,
            (SELECT MAX(COALESCE(m.editedAt, m.createdAt))
                FROM messages m JOIN chats c ON c.id = m.chatId
                WHERE c.folderId = f.id) AS lastActivityAt
        FROM folders f
        WHERE :query = '' OR f.id IN (
            SELECT c.folderId
            FROM chats c
            JOIN descendant_chats dc ON dc.root_id = c.id
            JOIN chats c2 ON c2.id = dc.chat_id
            LEFT JOIN messages m ON m.chatId = dc.chat_id
            WHERE c.folderId IS NOT NULL
              AND c.archived = 0
              AND (c2.title LIKE '%' || :query || '%' OR m.text LIKE '%' || :query || '%')
        )
        ORDER BY f.pinned DESC, COALESCE(lastActivityAt, f.createdAt) DESC
        """
    )
    fun observeFolderList(query: String): Flow<List<FolderListItem>>

    @Query("SELECT * FROM folders ORDER BY pinned DESC, createdAt DESC")
    fun observeFolders(): Flow<List<Folder>>

    @Query("SELECT * FROM folders ORDER BY id ASC")
    suspend fun getAllFolders(): List<Folder>

    @Query("SELECT * FROM folders WHERE id = :folderId")
    fun observeFolder(folderId: Long): Flow<Folder?>

    @Query("SELECT * FROM folders WHERE id = :folderId")
    suspend fun getFolder(folderId: Long): Folder?

    @Insert
    suspend fun insert(folder: Folder): Long

    @Delete
    suspend fun delete(folder: Folder)

    @Query("UPDATE folders SET title = :title WHERE id = :folderId")
    suspend fun rename(folderId: Long, title: String)

    @Query("UPDATE folders SET pinned = :pinned WHERE id = :folderId")
    suspend fun setPinned(folderId: Long, pinned: Boolean)

    @Query("UPDATE folders SET showInMainLists = :show WHERE id = :folderId")
    suspend fun setShowInMainLists(folderId: Long, show: Boolean)

    @Query("UPDATE chats SET folderId = :folderId WHERE id = :chatId")
    suspend fun setChatFolder(chatId: Long, folderId: Long?)

    /** Used when deleting a folder but keeping its notes: they just stop being in a folder. */
    @Query("UPDATE chats SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderForChats(folderId: Long)

    @Query("DELETE FROM chats WHERE folderId = :folderId")
    suspend fun deleteChatsInFolder(folderId: Long)

    @Query("DELETE FROM folders")
    suspend fun deleteAllFolders()
}
