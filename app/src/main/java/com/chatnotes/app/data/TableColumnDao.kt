package com.chatnotes.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TableColumnDao {

    @Query("SELECT * FROM table_columns WHERE chatId = :chatId ORDER BY position ASC")
    fun observeColumnsForChat(chatId: Long): Flow<List<TableColumn>>

    @Query("SELECT * FROM table_columns WHERE chatId = :chatId ORDER BY position ASC")
    suspend fun getColumnsForChat(chatId: Long): List<TableColumn>

    @Insert
    suspend fun insertAll(columns: List<TableColumn>)
}
