package com.nexo.data.mapper

import com.nexo.data.db.entity.FavoriteEntity
import com.nexo.data.db.entity.RecentEntity
import com.nexo.domain.model.FavoriteItem
import com.nexo.domain.model.FileType
import com.nexo.domain.model.RecentItem

fun FavoriteEntity.toDomain(): FavoriteItem = FavoriteItem(
    id = id,
    name = name,
    path = path,
    sourceId = sourceId,
    fileType = FileType.entries.getOrNull(fileTypeOrdinal) ?: FileType.UNKNOWN,
    addedAt = addedAt
)

fun FavoriteItem.toEntity(): FavoriteEntity = FavoriteEntity(
    id = id,
    name = name,
    path = path,
    sourceId = sourceId,
    fileTypeOrdinal = fileType.ordinal,
    addedAt = addedAt
)

fun RecentEntity.toDomain(): RecentItem = RecentItem(
    id = id,
    name = name,
    path = path,
    sourceId = sourceId,
    fileType = FileType.entries.getOrNull(fileTypeOrdinal) ?: FileType.UNKNOWN,
    openedAt = openedAt
)

fun RecentItem.toEntity(): RecentEntity = RecentEntity(
    id = id,
    name = name,
    path = path,
    sourceId = sourceId,
    fileTypeOrdinal = fileType.ordinal,
    openedAt = openedAt
)
