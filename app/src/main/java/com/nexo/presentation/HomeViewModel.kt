package com.nexo.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.usecase.GetRecentFilesUseCase
import com.nexo.domain.usecase.GetStorageInfoUseCase
import com.nexo.domain.util.NexoResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val storageName: String = "Armazenamento Interno",
    val storageUsedPercent: Int = 0,
    val storageFreeBytes: Long = 0L,
    val storageTotalBytes: Long = 0L,
    val recentFiles: List<FileItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getStorageInfoUseCase: GetStorageInfoUseCase,
    private val getRecentFilesUseCase: GetRecentFilesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val rootPath = FilePath("local", "/storage/emulated/0")
            when (val result = getStorageInfoUseCase(rootPath)) {
                NexoResult.Loading -> {}
                is NexoResult.Success -> _uiState.value = _uiState.value.copy(
                    storageName = result.data.displayName,
                    storageUsedPercent = result.data.usedPercentage,
                    storageFreeBytes = result.data.freeSpace,
                    storageTotalBytes = result.data.totalSpace,
                    isLoading = false
                )
                is NexoResult.Error -> _uiState.value = _uiState.value.copy(
                    error = result.exception.message,
                    isLoading = false
                )
            }

            getRecentFilesUseCase(20)
                .catch { emit(emptyList()) }
                .collect { recent ->
                    val mapped = recent.map { it.toFileItem() }
                    _uiState.value = _uiState.value.copy(recentFiles = mapped)
                }
        }
    }
}
