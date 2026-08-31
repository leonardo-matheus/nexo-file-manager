package com.nexo.domain.util

import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Aggregates multiple FileSource instances and dispatches operations
 * based on the sourceId in the FilePath.
 */
class CompositeFileSource(
    private val sources: Map<String, FileSource>
) {
    fun resolveSource(path: FilePath): FileSource? = sources[path.sourceId]

    fun getAvailableSources(): List<FileSource> = sources.values.toList()

    suspend fun list(path: FilePath): Flow<List<FileItem>> {
        return resolveSource(path)?.list(path) ?: flowOf(emptyList())
    }
}
