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

class BoxDataSource @Inject constructor(
    private val dispatchers: DispatcherProvider
) : FileSource {

    override val sourceId: String = "box"
    override val displayName: String = "Box"

    override suspend fun list(path: FilePath): Flow<List<FileItem>> = flowOf(emptyList())

    override suspend fun getItem(path: FilePath): NexoResult<FileItem> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("Box getItem not implemented"))
    }

    override suspend fun read(path: FilePath, maxReadBytes: Long): NexoResult<InputStream> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("Box read not implemented"))
        }

    override suspend fun write(path: FilePath, data: InputStream): NexoResult<Long> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("Box write not implemented"))
        }

    override suspend fun delete(path: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("Box delete not implemented"))
    }

    override suspend fun createDirectory(path: FilePath): NexoResult<FileItem> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("Box createDirectory not implemented"))
        }

    override suspend fun move(from: FilePath, to: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("Box move not implemented"))
    }

    override suspend fun copy(from: FilePath, to: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        NexoResult.Error(UnsupportedOperationException("Box copy not implemented"))
    }

    override suspend fun rename(from: FilePath, newName: String): NexoResult<FileItem> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("Box rename not implemented"))
        }

    override suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo> =
        withContext(dispatchers.io) {
            NexoResult.Error(UnsupportedOperationException("Box getStorageInfo not implemented"))
        }

    override fun canWrite(path: FilePath): Boolean = false

    override fun isRootRequired(path: FilePath): Boolean = false
}
