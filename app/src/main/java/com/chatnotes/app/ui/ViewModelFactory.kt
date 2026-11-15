package com.chatnotes.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.chatnotes.app.repository.NotesRepository
import com.chatnotes.app.ui.chat.ChatViewModel
import com.chatnotes.app.ui.chatlist.ChatListViewModel

class ChatListViewModelFactory(
    private val repository: NotesRepository,
    private val archived: Boolean = false,
    private val initialTypeFilter: String? = null,
    private val folderId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChatListViewModel(repository, archived, initialTypeFilter, folderId) as T
    }
}

class ChatViewModelFactory(
    private val repository: NotesRepository,
    private val chatId: Long
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChatViewModel(repository, chatId) as T
    }
}

class ManageTagsViewModelFactory(
    private val repository: NotesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return com.chatnotes.app.ui.tags.ManageTagsViewModel(repository) as T
    }
}
