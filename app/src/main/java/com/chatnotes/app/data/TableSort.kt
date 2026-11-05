package com.chatnotes.app.data

/** A view-only sort of a table chat by one column; the stored row order is never changed. */
data class TableSort(val columnIndex: Int, val descending: Boolean)

/** Header tap cycle for a column: ascending, then descending, then back to the stored order. */
fun TableSort?.nextFor(columnIndex: Int): TableSort? = when {
    this == null || this.columnIndex != columnIndex -> TableSort(columnIndex, descending = false)
    !descending -> TableSort(columnIndex, descending = true)
    else -> null
}

/**
 * Sorts table rows by [sort]. Stars compare numerically; text and dates compare case-insensitively
 * (dates are stored as yyyy-MM-dd, so that is chronological). Empty cells always go last. The sort
 * is stable, so ties keep the stored order.
 */
fun List<Message>.sortedForTable(columns: List<TableColumn>, sort: TableSort?): List<Message> {
    if (sort == null) return this
    val type = columns.getOrNull(sort.columnIndex)?.columnType ?: return this
    val keyed = map { message ->
        val cell = decodeTableRow(message.text).getOrElse(sort.columnIndex) { "" }.trim()
        message to cell
    }
    val (filled, empty) = keyed.partition { it.second.isNotEmpty() }
    val comparator: Comparator<Pair<Message, String>> = if (type == TableColumnType.STARS) {
        compareBy { it.second.toIntOrNull() ?: 0 }
    } else {
        compareBy(String.CASE_INSENSITIVE_ORDER) { it.second }
    }
    val sortedFilled = filled.sortedWith(if (sort.descending) comparator.reversed() else comparator)
    return (sortedFilled + empty).map { it.first }
}
