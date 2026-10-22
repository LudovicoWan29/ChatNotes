package com.chatnotes.app.export

enum class ExportFormat {
    MARKDOWN,
    PLAIN_TEXT;

    val exporter: ChatExporter
        get() = when (this) {
            MARKDOWN -> MarkdownExporter
            PLAIN_TEXT -> PlainTextExporter
        }
}
