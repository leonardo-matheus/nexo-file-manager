package com.nexo.domain.model

data class StorageInfo(
    val totalSpace: Long,
    val freeSpace: Long,
    val usedSpace: Long,
    val displayName: String,
    val path: String,
    val isPrimary: Boolean = false,
    val isRemovable: Boolean = false
) {
    val usedPercentage: Int
        get() = if (totalSpace > 0) ((usedSpace * 100) / totalSpace).toInt() else 0

    val freePercentage: Int
        get() = 100 - usedPercentage
}
