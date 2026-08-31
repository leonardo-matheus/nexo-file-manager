package com.nexo.data.repository

import com.nexo.common.di.DispatcherProvider
import com.nexo.data.db.dao.RecentDao
import com.nexo.data.db.entity.toDomain
import com.nexo.data.db.entity.toEntity
import com.nexo.domain.model.RecentItem
import com.nexo.domain.repository.RecentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RecentRepositoryImpl @Inject constructor(
    private val recentDao: RecentDao,
    private val dispatchers: DispatcherProvider
) : RecentRepository {

    override fun getRecentItems(limit: Int): Flow<List<RecentItem>> =
        recentDao.getRecentItems(limit).map { list -> list.map { it.toDomain() } }

    override suspend fun addRecent(item: RecentItem) = withContext(dispatchers.io) {
        recentDao.insertRecent(item.toEntity())
    }

    override suspend fun clearRecent() = withContext(dispatchers.io) {
        recentDao.clearAll()
    }

    override suspend fun removeRecent(path: String) = withContext(dispatchers.io) {
        recentDao.deleteByPath(path)
    }
}
