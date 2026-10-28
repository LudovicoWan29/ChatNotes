package com.chatnotes.app.data

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * A table-type chat stores one row per [Message], with the row's cell values
 * JSON-encoded into [Message.text] (one string per [TableColumn], in column order).
 */
private val TableRowJson = Json { ignoreUnknownKeys = true }

fun encodeTableRow(cells: List<String>): String = TableRowJson.encodeToString(cells)

fun decodeTableRow(text: String): List<String> =
    try {
        TableRowJson.decodeFromString<List<String>>(text)
    } catch (e: Exception) {
        emptyList()
    }

/** A single-line, human-readable preview of a table row, used anywhere a short label is needed. */
fun tableRowPreview(cells: List<String>): String =
    cells.filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Empty row" }
