package com.chatnotes.app.export

import com.chatnotes.app.util.DateTimeUtils
import java.text.SimpleDateFormat
import java.util.Locale

object MarkdownExporter {

    fun exportChat(chatExport: ChatExport): String {
        val sb = StringBuilder()
        sb.append("# ${chatExport.chat.emoji} ${chatExport.chat.title}\n\n")
        sb.append(exportedOnLine())
        sb.append(chatBody(chatExport.messages))
        return sb.toString()
    }

    private fun exportedOnLine(): String {
        return "_Exported from Chat Notes\n\n"
    }

    private fun chatBody(messages: List<MessageExport>, depth: Int = 0): String {
        if (messages.isEmpty()) return quotePrefix(depth) + "_No messages yet._\n\n"

        val sb = StringBuilder()
        var currentDayKey: Long? = null

        for (item in messages) {
            val message = item.message
            val dayKey = DateTimeUtils.formatDayKey(message.createdAt)
            if (dayKey != currentDayKey) {
                currentDayKey = dayKey
                sb.append(quotePrefix(depth))
                sb.append("#".repeat(3 + depth))
                sb.append(" ${DateTimeUtils.formatDateLabel(message.createdAt)}\n\n")
            }
            val time = DateTimeUtils.formatTime(message.createdAt)
            val edited = if (message.editedAt != null) " _(edited)_" else ""
            val text = message.text.replace("\n", "  \n" + quotePrefix(depth))
            sb.append(quotePrefix(depth))
            sb.append("**$time** — $text$edited\n\n")

            item.thread?.let { thread ->
                sb.append(quotePrefix(depth + 1))
                sb.append("**↳ Thread: ${thread.chat.emoji} ${thread.chat.title}**\n\n")
                sb.append(chatBody(thread.messages, depth + 1))
            }
        }
        return sb.toString()
    }

    private fun quotePrefix(depth: Int): String = "> ".repeat(depth)

    fun suggestedFileName(title: String): String {
        val sanitized = title.trim()
            .replace(Regex("[^A-Za-z0-9 _-]"), "")
            .replace(Regex("\\s+"), "-")
            .ifBlank { "chat" }
        return "$sanitized.md"
    }

    fun suggestedFileNameForAll(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(System.currentTimeMillis())
        return "chat-notes-export-$stamp.md"
    }
}
