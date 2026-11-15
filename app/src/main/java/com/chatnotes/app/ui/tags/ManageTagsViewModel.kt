package com.chatnotes.app.ui.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatnotes.app.data.Tag
import com.chatnotes.app.repository.NotesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ManageTagsViewModel(private val repository: NotesRepository) : ViewModel() {

    val tags: StateFlow<List<Tag>> = repository.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val usage: StateFlow<Map<Long, Int>> = repository.observeTagUsage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun addTag(name: String, color: Int) {
        viewModelScope.launch { repository.addTag(name, color) }
    }

    fun updateTag(tagId: Long, name: String, color: Int) {
        viewModelScope.launch { repository.updateTag(tagId, name, color) }
    }

    fun deleteTag(tagId: Long) {
        viewModelScope.launch { repository.deleteTag(tagId) }
    }
}
