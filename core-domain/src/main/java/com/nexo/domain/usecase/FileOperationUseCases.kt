package com.nexo.domain.usecase

import com.nexo.domain.model.FilePath
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.repository.FileRepository
import com.nexo.domain.util.NexoResult
import javax.inject.Inject

class GetStorageInfoUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(path: FilePath): NexoResult<StorageInfo> =
        repository.getStorageInfo(path)
}

class CreateDirectoryUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(path: FilePath, name: String): NexoResult<com.nexo.domain.model.FileItem> =
        repository.createDirectory(path.resolve(name))
}

class RenameItemUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(path: FilePath, newName: String): NexoResult<com.nexo.domain.model.FileItem> =
        repository.rename(path, newName)
}

class DeleteItemUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(path: FilePath): NexoResult<Unit> =
        repository.delete(path)
}

class MoveItemUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(from: FilePath, to: FilePath): NexoResult<Unit> =
        repository.move(from, to)
}

class CopyItemUseCase @Inject constructor(
    private val repository: FileRepository
) {
    suspend operator fun invoke(from: FilePath, to: FilePath): NexoResult<Unit> =
        repository.copy(from, to)
}
