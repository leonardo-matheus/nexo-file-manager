package com.nexo.presentation.cloud

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Public
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexo.common.network.SavedConnection
import com.nexo.data.repository.CloudRepository
import com.nexo.data.repository.ProviderInfo
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.util.NexoResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CloudUiState(
    val connectedServices: List<ConnectedService> = emptyList(),
    val savedConnections: List<SavedConnection> = emptyList(),
    val providers: List<ProviderInfo> = emptyList(),
    val currentPath: FilePath? = null,
    val files: List<FileItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ConnectedService(
    val sourceId: String,
    val displayName: String,
    val isConnected: Boolean,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color
)

@HiltViewModel
class CloudViewModel @Inject constructor(
    private val cloudRepository: CloudRepository,
    application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CloudUiState())
    val uiState: StateFlow<CloudUiState> = _uiState.asStateFlow()

    init {
        loadProviders()
        observeSavedConnections()
    }

    private fun loadProviders() {
        val providers = cloudRepository.getProviderInfo()
        val connectedServices = providers.map { info ->
            info.toConnectedService()
        }
        _uiState.value = _uiState.value.copy(
            providers = providers,
            connectedServices = connectedServices
        )
    }

    private fun observeSavedConnections() {
        viewModelScope.launch {
            cloudRepository.savedConnections
                .catch { emit(emptyList()) }
                .collect { connections ->
                    val updated = _uiState.value.connectedServices.map { service ->
                        val isConnected = connections.any { it.source.sourceId == service.sourceId && it.isConnected }
                        service.copy(isConnected = isConnected)
                    }
                    _uiState.value = _uiState.value.copy(
                        savedConnections = connections,
                        connectedServices = updated
                    )
                }
        }
    }

    fun connectService(serviceId: String) {
        val providerName = when (serviceId) {
            "gdrive" -> "Google Drive"
            "dropbox" -> "Dropbox"
            "onedrive" -> "OneDrive"
            "box" -> "Box"
            else -> serviceId
        }
        _uiState.value = _uiState.value.copy(
            error = "Conexao com $providerName em desenvolvimento"
        )
    }

    fun disconnectService(serviceId: String) {
        val connection = _uiState.value.savedConnections.find {
            it.source.sourceId == serviceId && it.isConnected
        }
        connection?.let {
            cloudRepository.updateConnectionStatus(it.config.id, false)
        }
    }

    fun navigateTo(path: FilePath) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, currentPath = path)
            when (val result = cloudRepository.list(path)) {
                is NexoResult.Success -> _uiState.value = _uiState.value.copy(
                    files = result.data,
                    isLoading = false
                )
                is NexoResult.Error -> _uiState.value = _uiState.value.copy(
                    error = result.exception.message,
                    isLoading = false
                )
                NexoResult.Loading -> {}
            }
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

private fun ProviderInfo.toConnectedService(): ConnectedService {
    val icon = when (iconName) {
        "cloud" -> Icons.Filled.Cloud
        "cloud_upload" -> Icons.Filled.CloudUpload
        "public" -> Icons.Filled.Public
        else -> Icons.Filled.Cloud
    }
    val (tint, bg) = when (sourceId) {
        "gdrive" -> Color(0xFF60A5FA) to Color(0xFF0A192F)
        "dropbox" -> Color(0xFF818CF8) to Color(0xFF1E1B4B)
        "onedrive" -> Color(0xFF2DD4BF) to Color(0xFF042F2E)
        "box" -> Color(0xFFF472B6) to Color(0xFF831843)
        "sftp" -> Color(0xFF2DD4BF) to Color(0xFF042F2E)
        "ftp" -> Color(0xFF34D399) to Color(0xFF022C22)
        else -> Color(0xFF60A5FA) to Color(0xFF0A192F)
    }
    return ConnectedService(
        sourceId = sourceId,
        displayName = displayName,
        isConnected = false,
        icon = icon,
        iconTint = tint,
        iconBg = bg
    )
}
