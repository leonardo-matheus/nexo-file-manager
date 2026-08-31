package com.nexo.presentation

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexo.domain.clipboard.ClipboardAction
import com.nexo.domain.clipboard.NexoClipboardManager
import com.nexo.domain.clipboard.ClipboardItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileType
import com.nexo.domain.usecase.AddToRecentUseCase
import com.nexo.domain.usecase.CopyItemUseCase
import com.nexo.domain.usecase.CreateDirectoryUseCase
import com.nexo.domain.usecase.DeleteItemUseCase
import com.nexo.domain.usecase.MoveItemUseCase
import com.nexo.domain.usecase.RenameItemUseCase
import com.nexo.domain.util.NexoResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class AppUiState(
    val currentTab: NexoRoute = NexoRoute.Home,
    val actionSheetItem: com.nexo.domain.model.FileItem? = null,
    val snackbarMessage: String? = null,
    val isFabOpen: Boolean = false,
    val navigateToViewer: ViewerNavEvent? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val addToRecentUseCase: AddToRecentUseCase,
    private val deleteItemUseCase: DeleteItemUseCase,
    private val renameItemUseCase: RenameItemUseCase,
    private val createDirectoryUseCase: CreateDirectoryUseCase,
    private val moveItemUseCase: MoveItemUseCase,
    private val copyItemUseCase: CopyItemUseCase,
    private val clipboardManager: NexoClipboardManager,
    application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    fun setTab(route: NexoRoute) {
        _uiState.value = _uiState.value.copy(
            currentTab = route,
            actionSheetItem = null,
            isFabOpen = false
        )
    }

    fun showActionSheet(file: com.nexo.domain.model.FileItem) {
        _uiState.value = _uiState.value.copy(actionSheetItem = file)
    }

    fun hideActionSheet() {
        _uiState.value = _uiState.value.copy(actionSheetItem = null)
    }

    fun toggleFab() {
        _uiState.value = _uiState.value.copy(isFabOpen = !_uiState.value.isFabOpen)
    }

    fun hideFab() {
        _uiState.value = _uiState.value.copy(isFabOpen = false)
    }

    fun showSnackbar(message: String) {
        _uiState.value = _uiState.value.copy(snackbarMessage = message)
        viewModelScope.launch {
            kotlinx.coroutines.delay(3000)
            _uiState.value = _uiState.value.copy(snackbarMessage = null)
        }
    }

    // Action sheet operations

    fun openFile(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
        val event = when (file.fileType) {
            FileType.IMAGE -> ViewerNavEvent.OpenImage(file.path, file.name)
            FileType.VIDEO -> ViewerNavEvent.OpenVideo(file.path, file.name)
            else -> {
                showSnackbar("Tipo de arquivo nao suportado: ${file.mimeType}")
                return
            }
        }
        _uiState.value = _uiState.value.copy(navigateToViewer = event)
    }

    fun onViewerNavigated() {
        _uiState.value = _uiState.value.copy(navigateToViewer = null)
    }

    fun renameFile(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
    }

    fun cutFile(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
        val path = FilePath("local", file.path)
        clipboardManager.cut(listOf(ClipboardItem(path, file.name, file.isDirectory)))
        showSnackbar("Recortado: ${file.name}")
    }

    fun copyFile(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
        val path = FilePath("local", file.path)
        clipboardManager.copy(listOf(ClipboardItem(path, file.name, file.isDirectory)))
        showSnackbar("Copiado: ${file.name}")
    }

    fun shareFile(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
        try {
            val fileObj = File(file.path)
            if (!fileObj.exists()) {
                showSnackbar("Arquivo nao encontrado")
                return
            }
            val app = getApplication<Application>()
            val uri = FileProvider.getUriForFile(
                app,
                "${app.packageName}.provider",
                fileObj
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = file.mimeType ?: "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Compartilhar ${file.name}")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(chooser)
        } catch (e: Exception) {
            showSnackbar("Erro ao compartilhar: ${e.message}")
        }
    }

    fun showProperties(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
        showSnackbar("${file.name} - ${file.size} bytes")
    }

    fun deleteFile(file: com.nexo.domain.model.FileItem) {
        hideActionSheet()
        viewModelScope.launch {
            val path = FilePath("local", file.path)
            when (val result = deleteItemUseCase(path)) {
                is NexoResult.Success -> showSnackbar("Excluido")
                is NexoResult.Error -> showSnackbar("Erro: ${result.exception.message}")
                NexoResult.Loading -> {}
            }
        }
    }
}
