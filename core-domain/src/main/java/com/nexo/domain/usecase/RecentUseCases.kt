package com.nexo.domain.usecase

import com.nexo.domain.model.FileItem
import com.nexo.domain.model.RecentItem
import com.nexo.domain.repository.RecentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecentFilesUseCase @Inject constructor(
    private val recentRepository: RecentRepository
) {
    operator fun invoke(limit: Int = 50): Flow<List<RecentItem>> =
        recentRepository.getRecentItems(limit)
}

class AddToRecentUseCase @Inject constructor(
    private val recentRepository: RecentRepository
) {
    suspend operator fun invoke(file: FileItem) {
        val item = RecentItem(
            name = file.name,
            path = file.path,
            fileType = file.fileType
        )
        recentRepository.addRecent(item)
    }
}
