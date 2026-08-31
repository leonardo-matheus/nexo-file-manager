package com.nexo.presentation.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexo.common.di.DispatcherProvider
import com.nexo.domain.clipboard.ClipboardAction
import com.nexo.domain.clipboard.NexoClipboardManager
import com.nexo.domain.clipboard.ClipboardItem
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileType
import com.nexo.domain.model.SortOrder
import com.nexo.domain.model.ViewMode
import com.nexo.domain.repository.SettingsRepository
import com.nexo.domain.usecase.CreateDirectoryUseCase
import com.nexo.domain.usecase.CopyItemUseCase
import com.nexo.domain.usecase.DeleteItemUseCase
import com.nexo.domain.usecase.GetFilesUseCase
import com.nexo.domain.usecase.MoveItemUseCase
import com.nexo.domain.usecase.RenameItemUseCase
import com.nexo.domain.usecase.SearchFilesUseCase
import com.nexo.domain.util.NexoResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FilesUiState(
    val currentPath: FilePath = FilePath("local", "/storage/emulated/0"),
    val pathSegments: List<Pair<String, FilePath>> = emptyList(),
    val files: List<FileItem> = emptyList(),
    val filteredFiles: List<FileItem> = emptyList(),
    val searchQuery: String = "",
    val isSelectMode: Boolean = false,
    val selectedFiles: Set<String> = emptySet(),
    val sortOrder: SortOrder = SortOrder.NAME_ASC,
    val showHidden: Boolean = false,
    val viewMode: ViewMode = ViewMode.LIST,
    val isLoading: Boolean = false,
    val error: String? = null,
    val categoryFilter: FileType? = null,
    val hasClipboardItems: Boolean = false
) {
    val selectedCount: Int get() = selectedFiles.size
    val isEmpty: Boolean get() = files.isEmpty() && !isLoading
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FilesViewModel @Inject constructor(
    private val getFilesUseCase: GetFilesUseCase,
    private val searchFilesUseCase: SearchFilesUseCase,
    private val settingsRepository: SettingsRepository,
    private val createDirectoryUseCase: CreateDirectoryUseCase,
    private val renameItemUseCase: RenameItemUseCase,
    private val deleteItemUseCase: DeleteItemUseCase,
    private val moveItemUseCase: MoveItemUseCase,
    private val copyItemUseCase: CopyItemUseCase,
    private val clipboardManager: NexoClipboardManager,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilesUiState())
    val uiState: StateFlow<FilesUiState> = _uiState.asStateFlow()

    // Dialog state
    private val _showRenameDialog = MutableStateFlow(false)
    private val _showDeleteDialog = MutableStateFlow(false)
    private val _showCreateFolderDialog = MutableStateFlow(false)
    private val _showPropertiesDialog = MutableStateFlow(false)
    private val _showActionSheet = MutableStateFlow(false)
    private val _selectedFileForAction = MutableStateFlow<FileItem?>(null)
    private val _operationMessage = MutableStateFlow<String?>(null)

    // File open events for navigation
    private val _openFileEvent = MutableSharedFlow<FileItem>()
    val openFileEvent: SharedFlow<FileItem> = _openFileEvent

    val showRenameDialog: StateFlow<Boolean> = _showRenameDialog.asStateFlow()
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog.asStateFlow()
    val showCreateFolderDialog: StateFlow<Boolean> = _showCreateFolderDialog.asStateFlow()
    val showPropertiesDialog: StateFlow<Boolean> = _showPropertiesDialog.asStateFlow()
    val showActionSheet: StateFlow<Boolean> = _showActionSheet.asStateFlow()
    val selectedFileForAction: StateFlow<FileItem?> = _selectedFileForAction.asStateFlow()
    val operationMessage: StateFlow<String?> = _operationMessage.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(hasClipboardItems = clipboardManager.hasItems)
        }
        viewModelScope.launch {
            combine(
                settingsRepository.getSortOrder(),
                settingsRepository.getViewMode(),
                settingsRepository.getShowHiddenFiles()
            ) { sortOrder, viewMode, showHidden ->
                Triple(sortOrder, viewMode, showHidden)
            }.collect { (sortOrder, viewMode, showHidden) ->
                _uiState.value = _uiState.value.copy(
                    sortOrder = sortOrder,
                    viewMode = viewMode,
                    showHidden = showHidden
                )
                reloadFiles()
            }
        }
        loadInitialPath()
    }

    private fun loadInitialPath() {
        navigateTo(FilePath("local", "/storage/emulated/0"))
    }

    fun navigateTo(path: FilePath) {
        _uiState.value = _uiState.value.copy(
            currentPath = path,
            pathSegments = buildPathSegments(path),
            isSelectMode = false,
            selectedFiles = emptySet()
        )
        reloadFiles()
    }

    fun navigateUp() {
        val current = _uiState.value.currentPath
        if (current.parent.absolutePath != current.absolutePath) {
            navigateTo(current.parent)
        }
    }

    fun navigateToSegment(index: Int) {
        val segments = _uiState.value.pathSegments
        if (index in segments.indices) {
            navigateTo(segments[index].second)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        if (query.isNotBlank()) {
            performSearch(query)
        } else {
            reloadFiles()
        }
    }

    fun enterSelectMode() {
        _uiState.value = _uiState.value.copy(isSelectMode = true, selectedFiles = emptySet())
    }

    fun exitSelectMode() {
        _uiState.value = _uiState.value.copy(isSelectMode = false, selectedFiles = emptySet())
    }

    fun toggleFileSelection(file: FileItem) {
        val current = _uiState.value.selectedFiles.toMutableSet()
        if (current.contains(file.path)) {
            current.remove(file.path)
        } else {
            current.add(file.path)
        }
        _uiState.value = _uiState.value.copy(selectedFiles = current)
    }

    fun selectAll() {
        val allPaths = _uiState.value.files.map { it.path }.toSet()
        _uiState.value = _uiState.value.copy(selectedFiles = allPaths)
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch {
            settingsRepository.setSortOrder(order)
        }
    }

    fun setViewMode(mode: ViewMode) {
        viewModelScope.launch {
            settingsRepository.setViewMode(mode)
        }
    }

    fun setShowHidden(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowHiddenFiles(show)
        }
    }

    private fun reloadFiles() {
        viewModelScope.launch(dispatchers.io) {
            val state = _uiState.value
            if (state.searchQuery.isNotBlank()) return@launch

            getFilesUseCase(state.currentPath)
                .catch { emit(emptyList()) }
                .collect { items ->
                    val filtered = filterAndSort(items, state.showHidden, state.sortOrder)
                    _uiState.value = state.copy(
                        files = items,
                        filteredFiles = filtered,
                        isLoading = false
                    )
                }
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch(dispatchers.io) {
            _uiState.value = _uiState.value.copy(isLoading = true)
            searchFilesUseCase(
                query = query,
                scopePath = _uiState.value.currentPath,
                recursive = false
            ).catch { emit(emptyList()) }
                .collect { results ->
                    _uiState.value = _uiState.value.copy(
                        filteredFiles = results,
                        isLoading = false
                    )
                }
        }
    }

    private fun filterAndSort(
        items: List<FileItem>,
        showHidden: Boolean,
        sortOrder: SortOrder
    ): List<FileItem> {
        val filtered = if (showHidden) items else items.filter { !it.isHidden }
        val (dirs, files) = filtered.partition { it.isDirectory }
        val sorted = when (sortOrder) {
            SortOrder.NAME_ASC -> dirs.sortedBy { it.name } + files.sortedBy { it.name }
            SortOrder.NAME_DESC -> dirs.sortedByDescending { it.name } + files.sortedByDescending { it.name }
            SortOrder.DATE_ASC -> filtered.sortedBy { it.lastModified }
            SortOrder.DATE_DESC -> filtered.sortedByDescending { it.lastModified }
            SortOrder.SIZE_ASC -> filtered.sortedBy { it.size }
            SortOrder.SIZE_DESC -> filtered.sortedByDescending { it.size }
            SortOrder.TYPE_ASC -> filtered.sortedBy { it.fileType.ordinal }
            SortOrder.TYPE_DESC -> filtered.sortedByDescending { it.fileType.ordinal }
        }
        return sorted
    }

    private fun buildPathSegments(path: FilePath): List<Pair<String, FilePath>> {
        val segments = mutableListOf<Pair<String, FilePath>>()
        var current = path
        while (!current.isRoot) {
            segments.add(0, Pair(current.name, current))
            current = current.parent
        }
        if (segments.isEmpty() || segments.first().first != "storage") {
            segments.add(0, Pair("Armazenamento", path))
        }
        return segments
    }

    // File operations

    fun onFileClick(file: FileItem) {
        if (file.isDirectory) {
            navigateTo(FilePath("local", file.path))
        } else {
            openFile(file)
        }
    }

    fun onFileLongClick(file: FileItem) {
        enterSelectMode()
        toggleFileSelection(file)
    }

    fun openFile(file: FileItem) {
        viewModelScope.launch {
            _openFileEvent.emit(file)
        }
    }

    fun showActionSheet(file: FileItem) {
        _selectedFileForAction.value = file
        _showActionSheet.value = true
    }

    fun dismissActionSheet() {
        _showActionSheet.value = false
        _selectedFileForAction.value = null
    }

    fun showRenameDialog(file: FileItem) {
        _selectedFileForAction.value = file
        _showActionSheet.value = false
        _showRenameDialog.value = true
    }

    fun dismissRenameDialog() {
        _showRenameDialog.value = false
        _selectedFileForAction.value = null
    }

    fun confirmRename(newName: String) {
        val file = _selectedFileForAction.value ?: return
        if (newName.isBlank() || newName == file.name) {
            dismissRenameDialog()
            return
        }
        viewModelScope.launch(dispatchers.io) {
            val path = FilePath("local", file.path)
            when (val result = renameItemUseCase(path, newName)) {
                is NexoResult.Success -> {
                    _operationMessage.value = "Renomeado com sucesso"
                    reloadFiles()
                }
                is NexoResult.Error -> {
                    _operationMessage.value = "Erro: ${result.exception.message}"
                }
                else -> {}
            }
            dismissRenameDialog()
        }
    }

    fun showDeleteDialog(file: FileItem) {
        _selectedFileForAction.value = file
        _showActionSheet.value = false
        _showDeleteDialog.value = true
    }

    fun dismissDeleteDialog() {
        _showDeleteDialog.value = false
        _selectedFileForAction.value = null
    }

    fun confirmDelete() {
        val file = _selectedFileForAction.value ?: return
        viewModelScope.launch(dispatchers.io) {
            val path = FilePath("local", file.path)
            when (val result = deleteItemUseCase(path)) {
                is NexoResult.Success -> {
                    _operationMessage.value = "Excluido com sucesso"
                    reloadFiles()
                }
                is NexoResult.Error -> {
                    _operationMessage.value = "Erro: ${result.exception.message}"
                }
                else -> {}
            }
            dismissDeleteDialog()
        }
    }

    fun showCreateFolderDialog() {
        _showActionSheet.value = false
        _showCreateFolderDialog.value = true
    }

    fun dismissCreateFolderDialog() {
        _showCreateFolderDialog.value = false
    }

    fun confirmCreateFolder(name: String) {
        if (name.isBlank()) {
            dismissCreateFolderDialog()
            return
        }
        viewModelScope.launch(dispatchers.io) {
            val current = _uiState.value.currentPath
            when (val result = createDirectoryUseCase(current, name)) {
                is NexoResult.Success -> {
                    _operationMessage.value = "Pasta criada"
                    reloadFiles()
                }
                is NexoResult.Error -> {
                    _operationMessage.value = "Erro: ${result.exception.message}"
                }
                else -> {}
            }
            dismissCreateFolderDialog()
        }
    }

    fun showPropertiesDialog(file: FileItem) {
        _selectedFileForAction.value = file
        _showActionSheet.value = false
        _showPropertiesDialog.value = true
    }

    fun dismissPropertiesDialog() {
        _showPropertiesDialog.value = false
        _selectedFileForAction.value = null
    }

    fun copySelectedFiles(destination: FilePath) {
        val selected = _uiState.value.selectedFiles
        if (selected.isEmpty()) return
        viewModelScope.launch(dispatchers.io) {
            var successCount = 0
            selected.forEach { pathStr ->
                val path = FilePath("local", pathStr)
                val name = path.name
                val dest = destination.resolve(name)
                when (copyItemUseCase(path, dest)) {
                    is NexoResult.Success -> successCount++
                    else -> {}
                }
            }
            _operationMessage.value = "$successCount item(ns) copiado(s)"
            exitSelectMode()
            _uiState.value = _uiState.value.copy(hasClipboardItems = clipboardManager.hasItems)
            reloadFiles()
        }
    }

    fun cutSelectedFiles(destination: FilePath) {
        val selected = _uiState.value.selectedFiles
        if (selected.isEmpty()) return
        viewModelScope.launch(dispatchers.io) {
            var successCount = 0
            selected.forEach { pathStr ->
                val path = FilePath("local", pathStr)
                val name = path.name
                val dest = destination.resolve(name)
                when (moveItemUseCase(path, dest)) {
                    is NexoResult.Success -> successCount++
                    else -> {}
                }
            }
            clipboardManager.clear()
            _operationMessage.value = "$successCount item(ns) movido(s)"
            exitSelectMode()
            _uiState.value = _uiState.value.copy(hasClipboardItems = false)
            reloadFiles()
        }
    }

    fun pasteFromClipboard() {
        if (!clipboardManager.hasItems) return
        val currentPath = _uiState.value.currentPath
        viewModelScope.launch(dispatchers.io) {
            when (clipboardManager.currentAction) {
                ClipboardAction.COPY -> {
                    clipboardManager.items.forEach { item ->
                        val from = item.path
                        val to = currentPath.resolve(item.name)
                        when (copyItemUseCase(from, to)) {
                            is NexoResult.Success -> _operationMessage.value = "Colado"
                            else -> {}
                        }
                    }
                }
                ClipboardAction.CUT -> {
                    clipboardManager.items.forEach { item ->
                        val from = item.path
                        val to = currentPath.resolve(item.name)
                        when (moveItemUseCase(from, to)) {
                            is NexoResult.Success -> _operationMessage.value = "Movido"
                            else -> {}
                        }
                    }
                    clipboardManager.clear()
                }
            }
            _uiState.value = _uiState.value.copy(hasClipboardItems = clipboardManager.hasItems)
            reloadFiles()
        }
    }

    fun clearSelection() {
        exitSelectMode()
    }

    fun dismissOperationMessage() {
        _operationMessage.value = null
    }
}
