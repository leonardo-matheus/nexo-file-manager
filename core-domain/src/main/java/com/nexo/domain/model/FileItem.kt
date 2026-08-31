package com.nexo.domain.model

data class FileItem(
    val name: String,
    val path: String,
    val size: Long,
    val isDirectory: Boolean,
    val lastModified: Long,
    val mimeType: String? = null,
    val fileType: FileType = FileType.fromMimeType(mimeType).let {
        if (it == FileType.UNKNOWN && mimeType == null) {
            val ext = name.substringAfterLast('.', "")
            FileType.fromExtension(ext.ifEmpty { null })
        } else it
    },
    val permissions: String? = null,
    val owner: String? = null,
    val isHidden: Boolean = name.startsWith(".")
) {
    val extension: String
        get() = if (isDirectory) "" else name.substringAfterLast('.', "").lowercase()
}
