package com.chatnotes.app.export

import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.TableColumn

data class ChatExport(
    val chat: Chat,
    val messages: List<MessageExport>,
    val tableColumns: List<TableColumn> = emptyList()
)

data class MessageExport(
    val message: Message,
    val thread: ChatExport?
)