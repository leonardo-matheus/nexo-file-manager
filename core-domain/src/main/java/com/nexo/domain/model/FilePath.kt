package com.nexo.domain.model

/**
 * Represents a path in a file system, supporting both local paths
 * and remote paths (cloud/network) via a source identifier.
 */
data class FilePath(
    val sourceId: String = "local",
    val absolutePath: String
) {
    val name: String
        get() = absolutePath.substringAfterLast('/', "")

    val parent: FilePath
        get() = FilePath(
            sourceId = sourceId,
            absolutePath = absolutePath.substringBeforeLast('/', "")
        )

    val isRoot: Boolean
        get() = absolutePath == "/" || absolutePath.isEmpty()

    fun resolve(segment: String): FilePath = when {
        segment == ".." -> parent
        segment.startsWith("/") -> FilePath(sourceId, segment)
        absolutePath.isEmpty() || absolutePath == "/" ->
            FilePath(sourceId, "/$segment")
        else -> FilePath(sourceId, "$absolutePath/$segment")
    }

    override fun toString(): String = "[$sourceId]$absolutePath"
}
