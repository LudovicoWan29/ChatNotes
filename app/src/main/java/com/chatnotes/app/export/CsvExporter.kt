package com.chatnotes.app.export

import com.chatnotes.app.data.decodeTableRow

/** CSV export for table-type chats only: one header row from the column names, one row per table row. */
object CsvExporter : ChatExporter {
    override val fileExtension = "csv"
    override val mimeType = "text/csv"

    override fun exportChat(chatExport: ChatExport): String {
        val sb = StringBuilder()
        sb.append(chatExport.tableColumns.joinToString(",") { escapeCsv(it.name) }).append("\r\n")
        for (item in chatExport.messages) {
            val cells = decodeTableRow(item.message.text)
            sb.append(chatExport.tableColumns.indices.joinToString(",") { index ->
                escapeCsv(cells.getOrElse(index) { "" })
            }).append("\r\n")
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        return if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
