package com.chatnotes.app.ui.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatnotes.app.backup.BackupJson
import com.chatnotes.app.backup.BackupPayload
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.Tag
import com.chatnotes.app.export.ExportFormat
import com.chatnotes.app.export.ExportRequest
import com.chatnotes.app.export.suggestedFileName
import com.chatnotes.app.repository.NotesRepository
import com.chatnotes.app.ui.theme.AvatarPalette
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.random.Random

private fun randomAvatarColorIndex(): Int = Random.nextInt(AvatarPalette.size)

class ChatListViewModel(
    private val repository: NotesRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val chatList: StateFlow<List<ChatListItem>> = searchQuery
        .flatMapLatest { query -> repository.observeChatList(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    val tags: StateFlow<List<Tag>> = repository.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatTags: StateFlow<Map<Long, List<Tag>>> = repository.observeChatTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch { repository.ensureDefaultTags() }
    }

    fun setChatTags(chatId: Long, tagIds: List<Long>) {
        viewModelScope.launch { repository.setTagsForChat(chatId, tagIds) }
    }

    private val exportChannel = Channel<ExportRequest>(Channel.BUFFERED)
    val exportRequests: Flow<ExportRequest> = exportChannel.receiveAsFlow()

    private val exportFolderChannel = Channel<List<ExportRequest>>(Channel.BUFFERED)
    val exportFolderRequests: Flow<List<ExportRequest>> = exportFolderChannel.receiveAsFlow()

    private val shareChannel = Channel<String>(Channel.BUFFERED)
    val shareRequests: Flow<String> = shareChannel.receiveAsFlow()

    fun createChat(title: String, emoji: String, onCreated: (Long) -> Unit) {
        val trimmed = title.trim().ifBlank { "New chat" }
        viewModelScope.launch {
            val id = repository.createChat(trimmed, emoji, randomAvatarColorIndex())
            onCreated(id)
        }
    }

    fun renameChat(chatId: Long, title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch { repository.renameChat(chatId, trimmed) }
    }

    fun togglePinned(item: ChatListItem) {
        viewModelScope.launch { repository.setPinned(item.id, !item.pinned) }
    }

    fun deleteChat(item: ChatListItem) {
        viewModelScope.launch {
            repository.getChat(item.id)?.let { repository.deleteChat(it) }
        }
    }

    fun exportChat(chatId: Long, format: ExportFormat) {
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

    fun exportAllChats(format: ExportFormat) {
        viewModelScope.launch {
            val chatExports = repository.buildAllChatsExport()
            val exporter = format.exporter
            val files = chatExports.map { chatExport ->
                ExportRequest(
                    fileName = exporter.suggestedFileName(chatExport.chat.title),
                    content = exporter.exportChat(chatExport),
                    mimeType = exporter.mimeType
                )
            }
            exportFolderChannel.send(files)
        }
    }

    fun shareChatAsText(chatId: Long) {
        viewModelScope.launch {
            val chatExport = repository.buildChatExport(chatId) ?: return@launch
            shareChannel.send(ExportFormat.MARKDOWN.exporter.exportChat(chatExport))
        }
    }

    fun backupNow() {
        viewModelScope.launch {
            val payload = repository.buildBackup()
            val json = BackupJson.encodeToString(payload)
            val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(System.currentTimeMillis())
            exportChannel.send(
                ExportRequest(
                    fileName = "chat-notes-backup-$stamp.json",
                    content = json,
                    mimeType = "application/json"
                )
            )
        }
    }

    fun restoreBackup(json: String, onResult: (success: Boolean, chatsImported: Int) -> Unit) {
        viewModelScope.launch {
            try {
                val payload = BackupJson.decodeFromString<BackupPayload>(json)
                repository.restoreBackup(payload)
                onResult(true, payload.chats.size)
            } catch (e: Exception) {
                onResult(false, 0)
            }
        }
    }
}
