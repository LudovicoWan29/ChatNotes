package com.chatnotes.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatnotes.app.backup.BackupJson
import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.Message
import com.chatnotes.app.data.TableColumn
import com.chatnotes.app.data.decodeTableRow
import com.chatnotes.app.data.encodeTableRow
import com.chatnotes.app.data.tableRowPreview
import com.chatnotes.app.export.ExportFormat
import com.chatnotes.app.export.ExportRequest
import com.chatnotes.app.export.suggestedFileName
import com.chatnotes.app.repository.NotesRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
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

    val messageTree: StateFlow<List<com.chatnotes.app.data.MessageNode>> = repository.observeMessageTree(chatId)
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

    val tableColumns: StateFlow<List<TableColumn>> = repository.observeTableColumns(chatId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val exportChannel = Channel<ExportRequest>(Channel.BUFFERED)
    val exportRequests: Flow<ExportRequest> = exportChannel.receiveAsFlow()

    private val shareChannel = Channel<String>(Channel.BUFFERED)
    val shareRequests: Flow<String> = shareChannel.receiveAsFlow()

    fun saveDraft(text: String) {
        viewModelScope.launch { repository.updateDraft(chatId, text) }
    }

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

    fun toggleMessageChecked(message: Message, onBlocked: () -> Unit = {}) {
        viewModelScope.launch {
            if (!repository.trySetMessageChecked(message.id, !message.checked)) onBlocked()
        }
    }

    fun addTableRow(cells: List<String>) {
        viewModelScope.launch { repository.sendMessage(chatId, encodeTableRow(cells)) }
    }

    fun editTableRow(message: Message, cells: List<String>) {
        viewModelScope.launch { repository.editMessage(message, encodeTableRow(cells)) }
    }

    fun deleteMessages(messages: List<Message>) {
        viewModelScope.launch { messages.forEach { repository.deleteMessage(it) } }
    }

    fun moveMessageIntoThread(messageId: Long, targetMessageId: Long) {
        viewModelScope.launch { repository.moveMessageIntoThread(messageId, targetMessageId) }
    }

    fun moveToNewChat(messageIds: Collection<Long>, name: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch { onDone(repository.moveMessagesToNewChat(messageIds, name) != null) }
    }

    fun openThread(message: Message, onReady: (Long) -> Unit) {
        viewModelScope.launch {
            val title = if (chat.value?.type == ChatType.TABLE) {
                tableRowPreview(decodeTableRow(message.text))
            } else {
                message.text.substringBefore('\n')
            }
            val threadId = repository.getOrCreateThread(chatId, message.id, title)
            onReady(threadId)
        }
    }

    fun renameChat(title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch { repository.renameChat(chatId, trimmed) }
    }

    fun convertToChecklist() {
        viewModelScope.launch { repository.convertNoteToChecklist(chatId) }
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

    fun exportChat(format: ExportFormat) {
        viewModelScope.launch {
            val chatExport = repository.buildChatExport(chatId) ?: return@launch
            val exporter = format.exporter
            exportChannel.send(
                ExportRequest(
                    fileName = exporter.suggestedFileName(chatExport.chat.title),
                    content = exporter.exportChat(chatExport),
                    mimeType = exporter.mimeType
                )
            )
        }
    }

    fun exportChatAsJson() {
        viewModelScope.launch {
            val payload = repository.buildChatBackup(chatId) ?: return@launch
            val title = payload.chats.first().title
            exportChannel.send(
                ExportRequest(
                    fileName = suggestedFileName(title, "json"),
                    content = BackupJson.encodeToString(payload),
                    mimeType = "application/json"
                )
            )
        }
    }

    fun shareChatAsText() {
        viewModelScope.launch {
            val chatExport = repository.buildChatExport(chatId) ?: return@launch
            shareChannel.send(ExportFormat.MARKDOWN.exporter.exportChat(chatExport))
        }
    }

    fun reorderMessages(messages: List<Message>) {
        viewModelScope.launch {
            repository.reorderMessages(messages)
        }
    }
}
