package com.chatnotes.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.Message
import com.chatnotes.app.export.ExportRequest
import com.chatnotes.app.export.MarkdownExporter
import com.chatnotes.app.repository.NotesRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: NotesRepository,
    private val chatId: Long
) : ViewModel() {

    val chat: StateFlow<Chat?> = repository.observeChat(chatId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val messages: StateFlow<List<Message>> = repository.observeMessages(chatId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val exportChannel = Channel<ExportRequest>(Channel.BUFFERED)
    val exportRequests: Flow<ExportRequest> = exportChannel.receiveAsFlow()

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { repository.sendMessage(chatId, trimmed) }
    }

    fun editMessage(message: Message, newText: String) {
        val trimmed = newText.trim()
        if (trimmed.isEmpty() || trimmed == message.text) return
        viewModelScope.launch { repository.editMessage(message, trimmed) }
    }

    fun deleteMessage(message: Message) {
        viewModelScope.launch { repository.deleteMessage(message) }
    }

    fun renameChat(title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch { repository.renameChat(chatId, trimmed) }
    }

    fun clearMessages() {
        viewModelScope.launch { repository.clearMessages(chatId) }
    }

    fun deleteChatAndNotify(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.getChat(chatId)?.let { repository.deleteChat(it) }
            onDeleted()
        }
    }

    fun exportChat() {
        viewModelScope.launch {
            val currentChat = chat.value ?: repository.getChat(chatId) ?: return@launch
            val currentMessages = repository.getMessages(chatId)
            exportChannel.send(
                ExportRequest(
                    fileName = MarkdownExporter.suggestedFileName(currentChat.title),
                    content = MarkdownExporter.exportChat(currentChat, currentMessages)
                )
            )
        }
    }
}
