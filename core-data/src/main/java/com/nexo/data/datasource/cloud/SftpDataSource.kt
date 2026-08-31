package com.nexo.data.datasource.cloud

import com.nexo.common.di.DispatcherProvider
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileSource
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject

class SftpDataSource @Inject constructor(
    private val dispatchers: DispatcherProvider
) : FileSource {

    override val sourceId: String = "sftp"
    override val displayName: String = "SFTP"

    override suspend fun list(path: FilePath): Flow<List<FileItem>> = flowOf(emptyList())

    override suspend fun getItem(path: FilePath): NexoResult<FileItem> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("SFTP getItem not implemented"))
    }

    override suspend fun read(path: FilePath, maxReadBytes: Long): NexoResult<InputStream> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("SFTP read not implemented"))
        }

    override suspend fun write(path: FilePath, data: InputStream): NexoResult<Long> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("SFTP write not implemented"))
        }

    override suspend fun delete(path: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("SFTP delete not implemented"))
    }

    override suspend fun createDirectory(path: FilePath): NexoResult<FileItem> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("SFTP createDirectory not implemented"))
        }

    override suspend fun move(from: FilePath, to: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("SFTP move not implemented"))
    }

    override suspend fun copy(from: FilePath, to: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("SFTP copy not implemented"))
    }

    override suspend fun rename(from: FilePath, newName: String): NexoResult<FileItem> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("SFTP rename not implemented"))
        }

    override suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("SFTP getStorageInfo not implemented"))
        }

    override fun canWrite(path: FilePath): Boolean = false

    override fun isRootRequired(path: FilePath): Boolean = false
}
