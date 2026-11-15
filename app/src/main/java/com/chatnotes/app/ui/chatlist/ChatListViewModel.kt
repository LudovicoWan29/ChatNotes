package com.chatnotes.app.ui.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chatnotes.app.backup.BackupJson
import com.chatnotes.app.backup.BackupPayload
import com.chatnotes.app.backup.MarkdownImporter
import com.chatnotes.app.data.ChatListItem
import com.chatnotes.app.data.ChatType
import com.chatnotes.app.data.FOLDER_EMOJI
import com.chatnotes.app.data.Folder
import com.chatnotes.app.data.FolderListItem
import com.chatnotes.app.data.Tag
import com.chatnotes.app.data.TableColumnSpec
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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
    private val repository: NotesRepository,
    private val archived: Boolean = false,
    initialTypeFilter: String? = null,
    /** Null = the main list (every note); otherwise only the notes added to that folder. */
    val folderId: Long? = null
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val typeFilter = MutableStateFlow(initialTypeFilter)
    private var typeChosenByUser = false

    /** Root screen only: the Folders tab lists folders instead of notes. */
    private val _showFolders = MutableStateFlow(false)
    val showFolders: StateFlow<Boolean> = _showFolders

    @OptIn(ExperimentalCoroutinesApi::class)
    val chatList: StateFlow<List<ChatListItem>> = combine(searchQuery, typeFilter, _showFolders) { query, type, folders -> Triple(query, type, folders) }
        .flatMapLatest { (query, type, folders) ->
            if (folders) flowOf(emptyList()) else repository.observeChatList(query, archived, type, folderId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedTypeFilter: StateFlow<String?> = typeFilter

    /** Folders are only listed on the root screen's Folders tab. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val folders: StateFlow<List<FolderListItem>> = if (folderId == null && !archived) {
        combine(searchQuery, _showFolders) { query, show -> query to show }
            .flatMapLatest { (query, show) -> if (show) repository.observeFolderList(query) else flowOf(emptyList()) }
    } else {
        flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** The folder being viewed (null on the root and archived screens). */
    val currentFolder: StateFlow<Folder?> = (folderId?.let { repository.observeFolder(it) } ?: flowOf(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Every folder, for the "add to folder" picker. */
    val allFolders: StateFlow<List<Folder>> = repository.observeFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val archivedCount: StateFlow<Int> = typeFilter
        .flatMapLatest { type -> repository.observeArchivedCount(type) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setTypeFilter(type: String?) {
        typeChosenByUser = true
        typeFilter.value = type
    }

    fun setShowFolders(show: Boolean) {
        _showFolders.value = show
    }

    /** The type tabs are mutually exclusive: one is always selected, and tapping the active one does nothing. */
    fun onTypeTabClicked(type: String) {
        _showFolders.value = false
        typeChosenByUser = true
        typeFilter.value = type
    }

    val tags: StateFlow<List<Tag>> = repository.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatTags: StateFlow<Map<Long, List<Tag>>> = repository.observeChatTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch { repository.ensureDefaultTags() }
        if (folderId != null && !archived) selectFirstNonEmptyType(folderId)
    }

    /** Opening a folder lands on the first type tab (notes, checklists, tables) that has chats in it. */
    private fun selectFirstNonEmptyType(folderId: Long) {
        viewModelScope.launch {
            val types = listOf(ChatType.NOTE, ChatType.CHECKLIST) + if (ChatType.TABLES_ENABLED) listOf(ChatType.TABLE) else emptyList()
            for (type in types) {
                if (repository.observeChatList("", false, type, folderId).first().isNotEmpty()) {
                    if (!typeChosenByUser) typeFilter.value = type
                    return@launch
                }
            }
        }
    }

    fun addTag(name: String, color: Int, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch { repository.addTag(name, color)?.let(onCreated) }
    }

    fun updateTag(tagId: Long, name: String, color: Int) {
        viewModelScope.launch { repository.updateTag(tagId, name, color) }
    }

    fun deleteTag(tagId: Long) {
        viewModelScope.launch { repository.deleteTag(tagId) }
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

    /** Set when a chat was just created, so the list is shown from the top when the user comes back to it. */
    private var scrollToTopPending = false

    fun consumeScrollToTop(): Boolean = scrollToTopPending.also { scrollToTopPending = false }

    fun createChat(
        title: String,
        emoji: String,
        type: String = ChatType.NOTE,
        columns: List<TableColumnSpec> = emptyList(),
        onCreated: (Long) -> Unit
    ) {
        val trimmed = title.trim().ifBlank { "New chat" }
        viewModelScope.launch {
            val id = repository.createChat(trimmed, emoji, randomAvatarColorIndex(), type, columns, folderId)
            scrollToTopPending = true
            onCreated(id)
        }
    }

    fun createFolder(title: String, showInMainLists: Boolean = true) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            repository.createFolder(trimmed, FOLDER_EMOJI, randomAvatarColorIndex(), showInMainLists)
        }
    }

    fun setFolderShowInMainLists(folderId: Long, show: Boolean) {
        viewModelScope.launch { repository.setFolderShowInMainLists(folderId, show) }
    }

    fun renameFolder(folderId: Long, title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch { repository.renameFolder(folderId, trimmed) }
    }

    fun toggleFolderPinned(item: FolderListItem) {
        viewModelScope.launch { repository.setFolderPinned(item.id, !item.pinned) }
    }

    fun deleteFolder(folderId: Long, deleteNotes: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteFolder(folderId, deleteNotes)
            onDone()
        }
    }

    fun moveChatToFolder(chatId: Long, folderId: Long?) {
        viewModelScope.launch { repository.moveChatToFolder(chatId, folderId) }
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

    fun setArchived(item: ChatListItem, archived: Boolean) {
        viewModelScope.launch { repository.setArchived(item.id, archived) }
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

    fun archiveChats(ids: List<Long>, archived: Boolean) {
        viewModelScope.launch { repository.archiveChats(ids, archived) }
    }

    fun deleteChats(ids: List<Long>) {
        viewModelScope.launch { repository.deleteChats(ids) }
    }

    /** One file per chat, saved to a folder the user picks. */
    fun exportChats(ids: List<Long>, format: ExportFormat) {
        viewModelScope.launch {
            val exporter = format.exporter
            val files = repository.buildChatsExport(ids).map { chatExport ->
                ExportRequest(
                    fileName = exporter.suggestedFileName(chatExport.chat.title),
                    content = exporter.exportChat(chatExport),
                    mimeType = exporter.mimeType
                )
            }
            if (files.isNotEmpty()) exportFolderChannel.send(files)
        }
    }

    /** All the chats in a single re-importable JSON file. */
    fun exportChatsAsJson(ids: List<Long>) {
        viewModelScope.launch {
            val payload = repository.buildChatsBackup(ids)
            if (payload.chats.isEmpty()) return@launch
            val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(System.currentTimeMillis())
            exportChannel.send(
                ExportRequest(
                    fileName = "chat-notes-selection-$stamp.json",
                    content = BackupJson.encodeToString(payload),
                    mimeType = "application/json"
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

    fun exportChatAsJson(chatId: Long) {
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

    /** Imports a single chat from a JSON export or a Markdown file, merging into the existing chats. */
    fun importChatFile(
        content: String,
        onResult: (success: Boolean, imported: Int, skipped: Int) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val payload = if (content.trimStart().startsWith("{")) {
                    BackupJson.decodeFromString<BackupPayload>(content)
                } else {
                    val chat = MarkdownImporter.parse(
                        markdown = content,
                        fallbackTitle = "Imported note",
                        colorSeed = randomAvatarColorIndex(),
                        now = System.currentTimeMillis()
                    ) ?: error("No messages found")
                    BackupPayload(exportedAt = System.currentTimeMillis(), chats = listOf(chat))
                }
                val result = repository.restoreBackup(payload, wipeExisting = false)
                onResult(true, result.imported, result.skipped)
            } catch (e: Exception) {
                onResult(false, 0, 0)
            }
        }
    }

    fun exportFolderAsJson(folderId: Long) {
        viewModelScope.launch {
            val payload = repository.buildFolderBackup(folderId) ?: return@launch
            val title = payload.folders.first().title
            exportChannel.send(
                ExportRequest(
                    fileName = suggestedFileName(title, "json"),
                    content = BackupJson.encodeToString(payload),
                    mimeType = "application/json"
                )
            )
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

    fun restoreBackup(
        json: String,
        wipeExisting: Boolean,
        onResult: (success: Boolean, imported: Int, skipped: Int) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val payload = BackupJson.decodeFromString<BackupPayload>(json)
                val result = repository.restoreBackup(payload, wipeExisting)
                onResult(true, result.imported, result.skipped)
            } catch (e: Exception) {
                onResult(false, 0, 0)
            }
        }
    }
}
