package com.chatnotes.app.export

import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.Message
import com.chatnotes.app.util.DateTimeUtils
import java.text.SimpleDateFormat
import java.util.Locale

object MarkdownExporter {

    fun exportChat(chat: Chat, messages: List<Message>): String {
        val sb = StringBuilder()
        sb.append("# ${chat.emoji} ${chat.title}\n\n")
        sb.append(exportedOnLine())
        sb.append(chatBody(messages))
        return sb.toString()
    }

    fun exportAll(chats: List<Pair<Chat, List<Message>>>): String {
        val sb = StringBuilder()
        sb.append("# Chat Notes export\n\n")
        sb.append(exportedOnLine())
        chats.forEachIndexed { index, (chat, messages) ->
            if (index > 0) sb.append("\n---\n\n")
            sb.append("## ${chat.emoji} ${chat.title}\n\n")
            sb.append(chatBody(messages))
        }
        return sb.toString()
    }

    private fun exportedOnLine(): String {
        val now = SimpleDateFormat("d MMMM yyyy, HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
//        return "_Exported from Chat Notes on $now_\n\n"
                return "_Exported from Chat Notes\n\n"
    }

    private fun chatBody(messages: List<Message>): String {
        if (messages.isEmpty()) return "_No messages yet._\n\n"

        val sb = StringBuilder()
        var currentDayKey: Long? = null

        for (message in messages) {
            val dayKey = DateTimeUtils.formatDayKey(message.createdAt)
            if (dayKey != currentDayKey) {
                currentDayKey = dayKey
                sb.append("### ${DateTimeUtils.formatDateLabel(message.createdAt)}\n\n")
            }
            val time = DateTimeUtils.formatTime(message.createdAt)
            val edited = if (message.editedAt != null) " _(edited)_" else ""
            val text = message.text.replace("\n", "  \n> ")
            sb.append("**$time** — $text$edited\n\n")
        }
        return sb.toString()
    }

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
