package com.nexo.domain.usecase

import com.nexo.domain.model.FavoriteItem
import com.nexo.domain.model.FileItem
import com.nexo.domain.repository.FavoriteRepository
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AddToFavoritesUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(file: FileItem): NexoResult<Long> {
        val item = FavoriteItem(
            name = file.name,
            path = file.path,
            fileType = file.fileType
        )
        return favoriteRepository.addFavorite(item)
    }
}

class RemoveFromFavoritesUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(path: String): NexoResult<Unit> =
        favoriteRepository.removeFavorite(path)
}

class GetFavoritesUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<FavoriteItem>> =
        favoriteRepository.getAllFavorites()
}
