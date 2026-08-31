package com.nexo.domain.model

data class FavoriteItem(
    val id: Long = 0,
    val name: String,
    val path: String,
    val sourceId: String = "local",
    val fileType: FileType,
    val addedAt: Long = System.currentTimeMillis()
)
