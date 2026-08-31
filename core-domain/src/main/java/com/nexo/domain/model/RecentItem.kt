package com.nexo.domain.model

data class RecentItem(
    val id: Long = 0,
    val name: String,
    val path: String,
    val sourceId: String = "local",
    val fileType: FileType,
    val openedAt: Long = System.currentTimeMillis()
) {
    fun toFileItem(): FileItem = FileItem(
        name = name,
        path = path,
        size = 0L,
        isDirectory = false,
        lastModified = openedAt,
        fileType = fileType
    )
}
