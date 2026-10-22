package com.chatnotes.app.export

data class ExportRequest(
    val fileName: String,
    val content: String,
    val mimeType: String
)
