package com.nexo.data.repository

import com.nexo.common.di.DispatcherProvider
import com.nexo.data.datasource.LocalFileDataSource
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileSource
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.repository.FileRepository
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject

class FileRepositoryImpl @Inject constructor(
    private val localDataSource: LocalFileDataSource,
    private val dispatchers: DispatcherProvider
) : FileRepository {

    override fun getSources(): Flow<List<FileSource>> {
        return kotlinx.coroutines.flow.flowOf(listOf(localDataSource))
    }

    override suspend fun list(path: FilePath): Flow<List<FileItem>> =
        localDataSource.list(path)

    override suspend fun getItem(path: FilePath): NexoResult<FileItem> =
        localDataSource.getItem(path)

    override suspend fun search(query: String, scope: FilePath?, recursive: Boolean): Flow<List<FileItem>> {
        return if (scope != null) {
            searchRecursive(scope, query.lowercase())
        } else {
            val root = FilePath("local", localDataSource.getDefaultPath())
            searchRecursive(root, query.lowercase())
        }
    }

    override suspend fun read(path: FilePath, maxBytes: Long): NexoResult<InputStream> =
        localDataSource.read(path, maxBytes)

    override suspend fun write(path: FilePath, data: InputStream): NexoResult<Long> =
        localDataSource.write(path, data)

    override suspend fun delete(path: FilePath): NexoResult<Unit> =
        localDataSource.delete(path)

    override suspend fun createDirectory(path: FilePath): NexoResult<FileItem> =
        localDataSource.createDirectory(path)

    override suspend fun move(from: FilePath, to: FilePath): NexoResult<Unit> =
        localDataSource.move(from, to)

    override suspend fun copy(from: FilePath, to: FilePath): NexoResult<Unit> =
        localDataSource.copy(from, to)

    override suspend fun rename(from: FilePath, newName: String): NexoResult<FileItem> =
        localDataSource.rename(from, newName)

    override suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo> =
        localDataSource.getStorageInfo(path)

    private suspend fun searchRecursive(root: FilePath, query: String): Flow<List<FileItem>> =
        kotlinx.coroutines.flow.flow {
            val results = mutableListOf<FileItem>()
            val stack = ArrayDeque<String>()
            stack.add(root.absolutePath)

            while (stack.isNotEmpty()) {
                val currentPath = stack.removeFirst()
                val items = localDataSource.list(FilePath(root.sourceId, currentPath)).first()
                for (item in items) {
                    if (item.name.contains(query, ignoreCase = true)) {
                        results += item
                    }
                    if (item.isDirectory && !item.isHidden) {
                        stack.add(item.path)
                    }
                }
            }
            emit(results)
        }
}
