package com.chatnotes.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM tags ORDER BY id ASC")
    fun observeTags(): Flow<List<Tag>>

    @Query("SELECT * FROM tags ORDER BY id ASC")
    suspend fun getAllTags(): List<Tag>

    @Query("SELECT COUNT(*) FROM tags")
    suspend fun count(): Int

    @Insert
    suspend fun insert(tag: Tag): Long

    @Query("UPDATE tags SET name = :name, color = :color WHERE id = :tagId")
    suspend fun updateTag(tagId: Long, name: String, color: Int)

    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteTag(tagId: Long)

    @Query("DELETE FROM chat_tag_cross_ref WHERE tagId = :tagId")
    suspend fun clearCrossRefsForTag(tagId: Long)

    @Query(
        """
        SELECT ctr.chatId AS chatId, t.id AS id, t.name AS name, t.color AS color
        FROM chat_tag_cross_ref ctr
        JOIN tags t ON t.id = ctr.tagId
        """
    )
    fun observeChatTagRows(): Flow<List<ChatTagRow>>

    @Query("SELECT tagId AS tagId, COUNT(*) AS count FROM chat_tag_cross_ref GROUP BY tagId")
    fun observeTagUsage(): Flow<List<TagUsage>>

    @Query("SELECT tagId FROM chat_tag_cross_ref WHERE chatId = :chatId")
    suspend fun getTagIdsForChat(chatId: Long): List<Long>

    @Query(
        """
        SELECT t.* FROM tags t
        JOIN chat_tag_cross_ref ctr ON ctr.tagId = t.id
        WHERE ctr.chatId = :chatId
        """
    )
    suspend fun getTagsForChat(chatId: Long): List<Tag>

    @Query("DELETE FROM chat_tag_cross_ref WHERE chatId = :chatId")
    suspend fun clearTagsForChat(chatId: Long)

    @Query("DELETE FROM chat_tag_cross_ref")
    suspend fun clearAllCrossRefs()

    @Insert
    suspend fun insertCrossRefs(crossRefs: List<ChatTagCrossRef>)
}
