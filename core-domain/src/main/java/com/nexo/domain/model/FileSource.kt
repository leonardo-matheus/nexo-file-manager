package com.nexo.domain.model

/**
 * Common interface for all file sources (local, root, cloud, network).
 * Implementations handle the actual I/O for each source type.
 */
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow

interface FileSource {
    val sourceId: String
    val displayName: String

    suspend fun list(path: FilePath): Flow<List<FileItem>>
    suspend fun getItem(path: FilePath): NexoResult<FileItem>
    suspend fun read(path: FilePath, maxReadBytes: Long = -1): NexoResult<java.io.InputStream>
    suspend fun write(path: FilePath, data: java.io.InputStream): NexoResult<Long>
    suspend fun delete(path: FilePath): NexoResult<Unit>
    suspend fun createDirectory(path: FilePath): NexoResult<com.nexo.domain.model.FileItem>
    suspend fun move(from: FilePath, to: FilePath): NexoResult<Unit>
    suspend fun copy(from: FilePath, to: FilePath): NexoResult<Unit>
    suspend fun rename(from: FilePath, newName: String): NexoResult<com.nexo.domain.model.FileItem>
    suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo>
    fun canWrite(path: FilePath): Boolean
    fun isRootRequired(path: FilePath): Boolean
}
