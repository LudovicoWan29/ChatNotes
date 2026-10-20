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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.distinctUntilChanged

class ChatViewModel(
    private val repository: NotesRepository,
    private val chatId: Long
) : ViewModel() {

    val chat: StateFlow<Chat?> = repository.observeChat(chatId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val messages: StateFlow<List<Message>> = repository.observeMessages(chatId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val threadReplyCounts: StateFlow<Map<Long, Int>> = repository.observeThreadSummaries(chatId)
        .map { summaries -> summaries.associate { it.messageId to it.replyCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val parentMessage: StateFlow<Message?> = chat
        .filterNotNull()
        .map { it.parentMessageId }
        .distinctUntilChanged()
        .map { parentId -> parentId?.let { repository.getMessage(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val originChatTitle: StateFlow<String?> = chat
        .filterNotNull()
        .map { it.parentChatId }
        .distinctUntilChanged()
        .map { parentChatId -> parentChatId?.let { repository.getOriginChatTitle(chatId) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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

    fun openThread(message: Message, onReady: (Long) -> Unit) {
        viewModelScope.launch {
            val title = if (message.text.length > 30) message.text.take(30) + "…" else message.text
            val threadId = repository.getOrCreateThread(chatId, message.id, title)
            onReady(threadId)
        }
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
            val chatExport = repository.buildChatExport(chatId) ?: return@launch
            exportChannel.send(
                ExportRequest(
                    fileName = MarkdownExporter.suggestedFileName(chatExport.chat.title),
                    content = MarkdownExporter.exportChat(chatExport)
                )
            )
        }
    }
}
