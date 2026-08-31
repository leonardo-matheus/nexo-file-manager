package com.nexo.domain.usecase

import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.repository.FileRepository
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFilesUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(path: FilePath): Flow<List<FileItem>> =
        repository.list(path)
}

class GetFileItemUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(path: FilePath): NexoResult<FileItem> =
        repository.getItem(path)
}
