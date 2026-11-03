package com.chatnotes.app.export

interface ChatExporter {
    val fileExtension: String
    val mimeType: String
    fun exportChat(chatExport: ChatExport): String
}

fun ChatExporter.suggestedFileName(title: String): String = suggestedFileName(title, fileExtension)

fun suggestedFileName(title: String, extension: String): String {
    val sanitized = title.trim()
        .replace(Regex("[^A-Za-z0-9 _-]"), "")
        .replace(Regex("\\s+"), "-")
        .ifBlank { "chat" }
    return "$sanitized.$extension"
}
