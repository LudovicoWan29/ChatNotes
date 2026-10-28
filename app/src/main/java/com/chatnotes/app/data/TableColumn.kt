package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val MIN_TABLE_COLUMNS = 2
const val MAX_TABLE_COLUMNS = 4

@Entity(
    tableName = "table_columns",
    foreignKeys = [
        ForeignKey(
            entity = Chat::class,
            parentColumns = ["id"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chatId")]
)
data class TableColumn(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val chatId: Long,
    val position: Int,
    val name: String,
    val isDate: Boolean = false
)

/** Column definition used when creating a new table chat, before a chatId exists. */
data class TableColumnSpec(val name: String, val isDate: Boolean = false)
