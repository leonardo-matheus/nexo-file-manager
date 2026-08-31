package com.nexo.domain.repository

import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileSource
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow

interface FileRepository {
    fun getSources(): Flow<List<FileSource>>
    suspend fun list(path: FilePath): Flow<List<FileItem>>
    suspend fun getItem(path: FilePath): NexoResult<FileItem>
    suspend fun search(query: String, scope: FilePath?, recursive: Boolean): Flow<List<FileItem>>
    suspend fun read(path: FilePath, maxBytes: Long = -1): NexoResult<java.io.InputStream>
    suspend fun write(path: FilePath, data: java.io.InputStream): NexoResult<Long>
    suspend fun delete(path: FilePath): NexoResult<Unit>
    suspend fun createDirectory(path: FilePath): NexoResult<com.nexo.domain.model.FileItem>
    suspend fun move(from: FilePath, to: FilePath): NexoResult<Unit>
    suspend fun copy(from: FilePath, to: FilePath): NexoResult<Unit>
    suspend fun rename(from: FilePath, newName: String): NexoResult<com.nexo.domain.model.FileItem>
    suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo>
}
