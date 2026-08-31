package com.nexo.data.repository

import com.nexo.common.di.DispatcherProvider
import com.nexo.data.db.dao.FavoriteDao
import com.nexo.data.db.entity.toEntity
import com.nexo.data.db.entity.toDomain
import com.nexo.domain.model.FavoriteItem
import com.nexo.domain.repository.FavoriteRepository
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val dispatchers: DispatcherProvider
) : FavoriteRepository {

    override fun getAllFavorites(): Flow<List<FavoriteItem>> =
        favoriteDao.getAllFavorites().map { list -> list.map { it.toDomain() } }

    override suspend fun getFavorite(path: String): FavoriteItem? = withContext(dispatchers.io) {
        favoriteDao.getFavorite(path)?.toDomain()
    }

    override suspend fun addFavorite(item: FavoriteItem): NexoResult<Long> = withContext(dispatchers.io) {
        try {
            val id = favoriteDao.insertFavorite(item.toEntity())
            NexoResult.Success(id)
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun removeFavorite(path: String): NexoResult<Unit> = withContext(dispatchers.io) {
        try {
            favoriteDao.deleteFavoriteByPath(path)
            NexoResult.Success(Unit)
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun isFavorite(path: String): Boolean = withContext(dispatchers.io) {
        favoriteDao.exists(path)
    }
}
