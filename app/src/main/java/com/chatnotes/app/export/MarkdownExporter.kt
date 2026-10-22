package com.chatnotes.app.export

object MarkdownExporter : ChatExporter {
    override val fileExtension = "md"
    override val mimeType = "text/markdown"

    override fun exportChat(chatExport: ChatExport): String {
        val sb = StringBuilder()
        sb.append("# ${chatExport.chat.title}\n")
        sb.append(chatBody(chatExport.messages))
        return sb.toString()
    }

    private fun chatBody(messages: List<MessageExport>, depth: Int = 0): String {
        if (messages.isEmpty()) return ""
        val sb = StringBuilder()

        for (item in messages) {
            val message = item.message
            var text = message.text.replace("\n", "  \n") // Two spaces before newline for Markdown line break
            if (depth == 0) text = "### $text\n"
            else text = quotePrefix(depth) + " $text"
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
