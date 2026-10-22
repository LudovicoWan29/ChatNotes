package com.chatnotes.app.export

object PlainTextExporter : ChatExporter {
    override val fileExtension = "txt"
    override val mimeType = "text/plain"

    override fun exportChat(chatExport: ChatExport): String {
        val sb = StringBuilder()
        sb.append(chatExport.chat.title).append("\n")
        sb.append(chatBody(chatExport.messages))
        return sb.toString()
    }

    private fun chatBody(messages: List<MessageExport>, depth: Int = 0): String {
        if (messages.isEmpty()) return ""
        val sb = StringBuilder()

        for (item in messages) {
            val message = item.message
            val text = if (depth == 0) message.text else "${quotePrefix(depth)} ${message.text}"
            sb.append(text).append("\n")

            item.thread?.let { thread ->
                sb.append(chatBody(thread.messages, depth + 1))
            }
            if (depth == 1) sb.append("\n---\n")
        }
        return sb.toString()
    }

    private fun quotePrefix(depth: Int): String = "  ".repeat(depth) + "-"
}
