package com.chatnotes.app.ui.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatnotes.app.data.Chat
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.export.ExportRequest
import com.chatnotes.app.export.MarkdownExporter
import com.chatnotes.app.repository.NotesRepository
import com.chatnotes.app.ui.theme.AvatarPalette
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

private fun randomAvatarColorIndex(): Int = Random.nextInt(AvatarPalette.size)

class ChatListViewModel(
    private val repository: NotesRepository
) : ViewModel() {

    val chatList: StateFlow<List<ChatListItem>> = repository.observeChatList()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val exportChannel = Channel<ExportRequest>(Channel.BUFFERED)
    val exportRequests: Flow<ExportRequest> = exportChannel.receiveAsFlow()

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

    fun exportChat(chatId: Long) {
        viewModelScope.launch {
            val chat = repository.getChat(chatId) ?: return@launch
            val messages = repository.getMessages(chatId)
            exportChannel.send(
                ExportRequest(
                    fileName = MarkdownExporter.suggestedFileName(chat.title),
                    content = MarkdownExporter.exportChat(chat, messages)
                )
            )
        }
    }

    fun exportAllChats() {
        viewModelScope.launch {
            val chats = repository.getAllChats()
            val pairs = chats.map { chat -> chat to repository.getMessages(chat.id) }
            exportChannel.send(
                ExportRequest(
                    fileName = MarkdownExporter.suggestedFileNameForAll(),
                    content = MarkdownExporter.exportAll(pairs)
                )
            )
        }
    }
}

fun chatAvatarColorIndex(item: Chat): Int = item.colorSeed % AvatarPalette.size
