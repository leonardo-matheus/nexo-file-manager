package com.nexo.domain.repository

import com.nexo.domain.model.FavoriteItem
import com.nexo.domain.model.RecentItem
import com.nexo.domain.model.SortOrder
import com.nexo.domain.model.ViewMode
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getAllFavorites(): Flow<List<FavoriteItem>>
    suspend fun getFavorite(path: String): FavoriteItem?
    suspend fun addFavorite(item: FavoriteItem): NexoResult<Long>
    suspend fun removeFavorite(path: String): NexoResult<Unit>
    suspend fun isFavorite(path: String): Boolean
}

interface RecentRepository {
    fun getRecentItems(limit: Int = 50): Flow<List<RecentItem>>
    suspend fun addRecent(item: RecentItem)
    suspend fun clearRecent()
    suspend fun removeRecent(path: String)
}

interface SettingsRepository {
    fun getSortOrder(): Flow<SortOrder>
    suspend fun setSortOrder(order: SortOrder)
    fun getViewMode(): Flow<ViewMode>
    suspend fun setViewMode(mode: ViewMode)
    fun getShowHiddenFiles(): Flow<Boolean>
    suspend fun setShowHiddenFiles(show: Boolean)
    fun isAppLockEnabled(): Flow<Boolean>
    suspend fun setAppLockEnabled(enabled: Boolean)
}
