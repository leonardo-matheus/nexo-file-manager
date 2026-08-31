package com.nexo.common.network

import com.nexo.domain.model.FileSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class ConnectionConfig(
    val id: String,
    val name: String,
    val host: String,
    val port: Int,
    val username: String,
    val password: String,
    val protocol: Protocol
)

enum class Protocol {
    FTP, FTPS, SFTP, SMB
}

data class SavedConnection(
    val config: ConnectionConfig,
    val source: FileSource,
    val isConnected: Boolean = false
)

@Singleton
class ConnectionManager @Inject constructor() {
    private val _connections = MutableStateFlow<List<SavedConnection>>(emptyList())
    val connections: Flow<List<SavedConnection>> = _connections

    fun addConnection(config: ConnectionConfig, source: FileSource) {
        _connections.value = _connections.value + SavedConnection(config, source)
    }

    fun removeConnection(id: String) {
        _connections.value = _connections.value.filter { it.config.id != id }
    }

    fun updateConnectionStatus(id: String, isConnected: Boolean) {
        _connections.value = _connections.value.map {
            if (it.config.id == id) it.copy(isConnected = isConnected) else it
        }
    }
}
