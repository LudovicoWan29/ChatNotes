package com.chatnotes.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val MIN_TABLE_COLUMNS = 2
const val MAX_TABLE_COLUMNS = 4
const val MAX_STARS = 5

object TableColumnType {
    const val TEXT = "TEXT"
    const val DATE = "DATE"
    const val STARS = "STARS"
}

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
    val columnType: String = TableColumnType.TEXT
)

/** Column definition used when creating a new table chat, before a chatId exists. */
data class TableColumnSpec(val name: String, val columnType: String = TableColumnType.TEXT)

/** Renders a 0-5 star rating as a fixed-width unicode string, e.g. "★★★☆☆" for 3. */
fun starsText(value: Int): String {
    val filled = value.coerceIn(0, MAX_STARS)
    return "★".repeat(filled) + "☆".repeat(MAX_STARS - filled)
}
