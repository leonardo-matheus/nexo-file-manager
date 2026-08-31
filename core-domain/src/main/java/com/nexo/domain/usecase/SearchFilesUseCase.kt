package com.nexo.domain.usecase

import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.repository.FileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchFilesUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(
        query: String,
        scopePath: FilePath? = null,
        recursive: Boolean = false
    ): Flow<List<FileItem>> = repository.search(query, scopePath, recursive)
}
