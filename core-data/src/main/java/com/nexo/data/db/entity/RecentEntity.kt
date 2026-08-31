package com.nexo.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nexo.domain.model.FileType
import com.nexo.domain.model.RecentItem

@Entity(tableName = "recent_files")
data class RecentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val path: String,
    val sourceId: String,
    val fileTypeOrdinal: Int,
    val openedAt: Long
)

fun RecentEntity.toDomain(): RecentItem = RecentItem(
    name = name,
    path = path,
    sourceId = sourceId,
    fileType = FileType.entries[fileTypeOrdinal],
    openedAt = openedAt
)

fun RecentItem.toEntity(): RecentEntity = RecentEntity(
    name = name,
    path = path,
    sourceId = sourceId,
    fileTypeOrdinal = fileType.ordinal,
    openedAt = openedAt
)
