package com.nexo.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nexo.domain.model.FileType
import com.nexo.domain.model.FavoriteItem

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val path: String,
    val sourceId: String,
    val fileTypeOrdinal: Int,
    val addedAt: Long
)

fun FavoriteEntity.toDomain(): FavoriteItem = FavoriteItem(
    name = name,
    path = path,
    sourceId = sourceId,
    fileType = FileType.entries[fileTypeOrdinal],
    addedAt = addedAt
)

fun FavoriteItem.toEntity(): FavoriteEntity = FavoriteEntity(
    name = name,
    path = path,
    sourceId = sourceId,
    fileTypeOrdinal = fileType.ordinal,
    addedAt = addedAt
)
