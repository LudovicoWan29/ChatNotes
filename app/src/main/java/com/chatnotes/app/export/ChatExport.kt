package com.chatnotes.app.export

import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.Message

data class ChatExport(
    val chat: Chat,
    val messages: List<MessageExport>
)

data class MessageExport(
    val message: Message,
    val thread: ChatExport?
)