package com.nexo.presentation.cloud

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexo.common.network.ConnectionManager
import com.nexo.common.network.ConnectionConfig
import com.nexo.common.network.Protocol
import com.nexo.common.network.SavedConnection
import com.nexo.data.datasource.cloud.FtpDataSource
import com.nexo.data.datasource.cloud.SftpDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CloudScreenUiState(
    val savedConnections: List<SavedConnection> = emptyList(),
    val showConnectionDialog: Boolean = false
)

@HiltViewModel
class CloudScreenViewModel @Inject constructor(
    private val connectionManager: ConnectionManager,
    private val ftpDataSource: FtpDataSource,
    private val sftpDataSource: SftpDataSource,
    application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CloudScreenUiState())
    val uiState: StateFlow<CloudScreenUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            connectionManager.connections.collect { connections ->
                _uiState.value = _uiState.value.copy(savedConnections = connections)
            }
        }
    }

    fun showConnectionDialog() {
        _uiState.value = _uiState.value.copy(showConnectionDialog = true)
    }

    fun hideConnectionDialog() {
        _uiState.value = _uiState.value.copy(showConnectionDialog = false)
    }

    fun connect(
        name: String,
        host: String,
        port: Int,
        username: String,
        password: String,
        protocol: Protocol
    ) {
        val config = ConnectionConfig(
            id = System.currentTimeMillis().toString(),
            name = name,
            host = host,
            port = port,
            username = username,
            password = password,
            protocol = protocol
        )

        val source = when (protocol) {
            Protocol.FTP, Protocol.FTPS -> ftpDataSource
            Protocol.SFTP -> sftpDataSource
            Protocol.SMB -> sftpDataSource
        }

        connectionManager.addConnection(config, source)
        _uiState.value = _uiState.value.copy(showConnectionDialog = false)
    }

    fun disconnect(connectionId: String) {
        connectionManager.removeConnection(connectionId)
    }
}
