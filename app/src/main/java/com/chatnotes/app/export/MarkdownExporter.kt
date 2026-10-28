package com.chatnotes.app.export

import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.TableColumnType
import com.chatnotes.app.data.decodeTableRow
import com.chatnotes.app.data.starsText
import com.chatnotes.app.data.tableRowPreview

object MarkdownExporter : ChatExporter {
    override val fileExtension = "md"
    override val mimeType = "text/markdown"

    override fun exportChat(chatExport: ChatExport): String {
        val sb = StringBuilder()
        sb.append("# ${chatExport.chat.title}\n")
        if (chatExport.chat.type == ChatType.TABLE) {
            sb.append(tableBody(chatExport))
        } else {
            sb.append(chatBody(chatExport.messages, chatExport.chat.type == ChatType.CHECKLIST))
        }
        return sb.toString()
    }

    private fun tableBody(chatExport: ChatExport): String {
        val columns = chatExport.tableColumns
        if (columns.isEmpty()) return ""
        val sb = StringBuilder()
        sb.append("\n")
        sb.append("| ").append(columns.joinToString(" | ") { escapeCell(it.name) }).append(" |\n")
        sb.append("| ").append(columns.joinToString(" | ") { "---" }).append(" |\n")
        for (item in chatExport.messages) {
            val cells = decodeTableRow(item.message.text)
            sb.append("| ")
                .append(
                    columns.indices.joinToString(" | ") { index ->
                        val raw = cells.getOrElse(index) { "" }
                        val value = if (columns[index].columnType == TableColumnType.STARS) {
                            starsText(raw.toIntOrNull() ?: 0)
                        } else {
                            raw
                        }
                        escapeCell(value)
                    }
                )
                .append(" |\n")
        }

        val threadedRows = chatExport.messages.mapNotNull { item -> item.thread?.let { item to it } }
        if (threadedRows.isNotEmpty()) {
            sb.append("\n")
            threadedRows.forEach { (item, thread) ->
                sb.append("### ").append(tableRowPreview(decodeTableRow(item.message.text))).append("\n")
                sb.append(chatBody(thread.messages, thread.chat.type == ChatType.CHECKLIST, depth = 1))
                sb.append("\n---\n")
            }
        }
        return sb.toString()
    }

    private fun escapeCell(value: String): String = value.replace("|", "\\|").replace("\n", " ")

    private fun chatBody(messages: List<MessageExport>, isChecklist: Boolean, depth: Int = 0): String {
        if (messages.isEmpty()) return ""
        val sb = StringBuilder()

        for (item in messages) {
            val message = item.message
            val rawText = message.text.replace("\n", "  \n") // Two spaces before newline for Markdown line break
            val text = when {
                isChecklist -> "${"  ".repeat(depth)}- [${if (message.checked) "x" else " "}] $rawText"
                depth == 0 -> "### $rawText\n"
                else -> quotePrefix(depth) + " $rawText"
            }
            sb.append(text).append("\n")

            item.thread?.let { thread ->
                sb.append(chatBody(thread.messages, thread.chat.type == ChatType.CHECKLIST, depth + 1))
            }
            if (depth == 1) sb.append("\n---\n")
        }
        return sb.toString()
    }

    private fun quotePrefix(depth: Int): String = "  ".repeat(depth) + "-"
}
