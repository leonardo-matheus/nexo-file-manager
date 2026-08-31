package com.nexo.data.repository

import com.nexo.common.di.DispatcherProvider
import com.nexo.common.network.ConnectionConfig
import com.nexo.common.network.ConnectionManager
import com.nexo.common.network.Protocol
import com.nexo.common.network.SavedConnection
import com.nexo.data.datasource.cloud.BoxDataSource
import com.nexo.data.datasource.cloud.DropboxDataSource
import com.nexo.data.datasource.cloud.FtpDataSource
import com.nexo.data.datasource.cloud.GoogleDriveDataSource
import com.nexo.data.datasource.cloud.OneDriveDataSource
import com.nexo.data.datasource.cloud.SftpDataSource
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileSource
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudRepository @Inject constructor(
    private val connectionManager: ConnectionManager,
    private val googleDriveDataSource: GoogleDriveDataSource,
    private val dropboxDataSource: DropboxDataSource,
    private val oneDriveDataSource: OneDriveDataSource,
    private val boxDataSource: BoxDataSource,
    private val sftpDataSource: SftpDataSource,
    private val ftpDataSource: FtpDataSource,
    private val dispatchers: DispatcherProvider
) {

    val savedConnections: Flow<List<SavedConnection>> = connectionManager.connections

    fun addConnection(config: ConnectionConfig, source: FileSource) {
        connectionManager.addConnection(config, source)
    }

    fun removeConnection(id: String) {
        connectionManager.removeConnection(id)
    }

    fun updateConnectionStatus(id: String, isConnected: Boolean) {
        connectionManager.updateConnectionStatus(id, isConnected)
    }

    fun getSources(): List<FileSource> = listOf(
        googleDriveDataSource,
        dropboxDataSource,
        oneDriveDataSource,
        boxDataSource,
        sftpDataSource,
        ftpDataSource
    )

    fun getProviderInfo(): List<ProviderInfo> = listOf(
        ProviderInfo("gdrive", "Google Drive", "cloud"),
        ProviderInfo("dropbox", "Dropbox", "cloud_upload"),
        ProviderInfo("onedrive", "OneDrive", "cloud"),
        ProviderInfo("box", "Box", "cloud_upload"),
        ProviderInfo("sftp", "SFTP", "public"),
        ProviderInfo("ftp", "FTP", "public")
    )

    suspend fun list(path: FilePath): NexoResult<List<FileItem>> {
        val source = resolveSource(path.sourceId)
            ?: return NexoResult.Error(IllegalArgumentException("Fonte desconhecida: ${path.sourceId}"))
        return try {
            val items = source.list(path).first()
            NexoResult.Success(items)
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    suspend fun getItem(path: FilePath): NexoResult<FileItem> {
        val source = resolveSource(path.sourceId)
            ?: return NexoResult.Error(IllegalStateException("Fonte desconhecida"))
        return source.getItem(path)
    }

    suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo> {
        val source = resolveSource(path.sourceId)
            ?: return NexoResult.Error(IllegalStateException("Fonte desconhecida"))
        return source.getStorageInfo(path)
    }

    private fun resolveSource(sourceId: String): FileSource? {
        return when (sourceId) {
            "gdrive" -> googleDriveDataSource
            "dropbox" -> dropboxDataSource
            "onedrive" -> oneDriveDataSource
            "box" -> boxDataSource
            "sftp" -> sftpDataSource
            "ftp" -> ftpDataSource
            else -> null
        }
    }
}

data class ProviderInfo(
    val sourceId: String,
    val displayName: String,
    val iconName: String
)
