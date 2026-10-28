package com.chatnotes.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    private fun calendarFor(millis: Long): Calendar =
        Calendar.getInstance().apply { timeInMillis = millis }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    fun formatTime(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))

    fun formatDayKey(millis: Long): Long {
        val cal = calendarFor(millis)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** "Today", "Yesterday", or a localized date, for sticky date separators and markdown headings. */
    fun formatDateLabel(millis: Long): String {
        val target = calendarFor(millis)
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            isSameDay(target, today) -> "Today"
            isSameDay(target, yesterday) -> "Yesterday"
            target.get(Calendar.YEAR) == today.get(Calendar.YEAR) ->
                SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(millis))
            else ->
                SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(millis))
        }
    }

    /** Short preview-friendly timestamp used in the chat list, e.g. "14:32" or "12/03/25". */
    fun formatListTimestamp(millis: Long): String {
        val target = calendarFor(millis)
        val today = Calendar.getInstance()
        return if (isSameDay(target, today)) {
            formatTime(millis)
        } else {
            SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(millis))
        }
    }

    fun formatFullTimestamp(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

    /** Plain, sortable, locale-independent date used for table date cells and CSV export. */
    fun formatSimpleDate(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun parseSimpleDateOrNull(value: String): Long? =
        try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value)?.time
        } catch (e: Exception) {
            null
        }
}
