package com.nexo.data.datasource

import android.content.Context
import android.os.Environment
import com.nexo.common.di.DispatcherProvider
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.FileSource
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.util.NexoResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject

class LocalFileDataSource @Inject constructor(
    private val context: Context,
    private val dispatchers: DispatcherProvider
) : FileSource {

    override val sourceId: String = "local"
    override val displayName: String = "Armazenamento Interno"

    override suspend fun list(path: FilePath): Flow<List<FileItem>> = flow {
        withContext(dispatchers.io) {
            val dir = File(path.absolutePath)
            if (!dir.exists() || !dir.isDirectory) {
                emit(emptyList())
                return@withContext
            }
            val files = dir.listFiles() ?: emptyArray()
            emit(
                files.map { file ->
                    FileItem(
                        name = file.name,
                        path = file.absolutePath,
                        size = if (file.isDirectory) 0 else file.length(),
                        isDirectory = file.isDirectory,
                        lastModified = file.lastModified(),
                        mimeType = if (file.isDirectory) null else getMimeType(file),
                        isHidden = file.isHidden
                    )
                }.sortedWith(compareByDescending<FileItem> { it.isDirectory }.thenBy { it.name })
            )
        }
    }

    override suspend fun getItem(path: FilePath): NexoResult<FileItem> = withContext(dispatchers.io) {
        val file = File(path.absolutePath)
        if (!file.exists()) {
            NexoResult.Error(IllegalArgumentException("File not found: ${path.absolutePath}"))
        } else {
            NexoResult.Success(
                FileItem(
                    name = file.name,
                    path = file.absolutePath,
                    size = if (file.isDirectory) 0 else file.length(),
                    isDirectory = file.isDirectory,
                    lastModified = file.lastModified(),
                    mimeType = if (file.isDirectory) null else getMimeType(file),
                    isHidden = file.isHidden
                )
            )
        }
    }

    override suspend fun read(path: FilePath, maxReadBytes: Long): NexoResult<InputStream> =
        withContext(dispatchers.io) {
            try {
                val file = File(path.absolutePath)
                if (!file.exists()) return@withContext NexoResult.Error(FileNotFoundException(path.absolutePath))
                NexoResult.Success(FileInputStream(file))
            } catch (e: Exception) {
                NexoResult.Error(e)
            }
        }

    override suspend fun write(path: FilePath, data: InputStream): NexoResult<Long> = withContext(dispatchers.io) {
        try {
            val file = File(path.absolutePath)
            file.parentFile?.mkdirs()
            FileOutputStream(file).use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total: Long = 0
                var read: Int
                while (data.read(buffer).also { read = it } != -1) {
                    output.write(buffer, 0, read)
                    total += read
                }
                NexoResult.Success(total)
            }
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun delete(path: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        try {
            val file = File(path.absolutePath)
            if (!file.exists()) return@withContext NexoResult.Error(FileNotFoundException(path.absolutePath))
            if (file.deleteRecursively()) NexoResult.Success(Unit)
            else NexoResult.Error(IOException("Failed to delete: ${path.absolutePath}"))
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun createDirectory(path: FilePath): NexoResult<FileItem> = withContext(dispatchers.io) {
        try {
            val file = File(path.absolutePath)
            if (file.mkdirs() || file.exists()) {
                NexoResult.Success(
                    FileItem(
                        name = file.name,
                        path = file.absolutePath,
                        size = 0,
                        isDirectory = true,
                        lastModified = file.lastModified()
                    )
                )
            } else {
                NexoResult.Error(IOException("Failed to create directory: ${path.absolutePath}"))
            }
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun move(from: FilePath, to: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        try {
            val src = File(from.absolutePath)
            val dst = File(to.absolutePath)
            dst.parentFile?.mkdirs()
            if (src.renameTo(dst)) NexoResult.Success(Unit)
            else NexoResult.Error(IOException("Failed to move ${from.absolutePath} to ${to.absolutePath}"))
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun copy(from: FilePath, to: FilePath): NexoResult<Unit> = withContext(dispatchers.io) {
        try {
            val src = File(from.absolutePath)
            val dst = File(to.absolutePath)
            dst.parentFile?.mkdirs()
            src.copyTo(dst, overwrite = false)
            NexoResult.Success(Unit)
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun rename(from: FilePath, newName: String): NexoResult<FileItem> = withContext(dispatchers.io) {
        try {
            val src = File(from.absolutePath)
            val dst = File(src.parent, newName)
            if (src.renameTo(dst)) {
                NexoResult.Success(
                    FileItem(
                        name = dst.name,
                        path = dst.absolutePath,
                        size = if (dst.isDirectory) 0 else dst.length(),
                        isDirectory = dst.isDirectory,
                        lastModified = dst.lastModified(),
                        mimeType = if (dst.isDirectory) null else getMimeType(dst),
                        isHidden = dst.isHidden
                    )
                )
            } else {
                NexoResult.Error(IOException("Failed to rename"))
            }
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override suspend fun getStorageInfo(path: FilePath): NexoResult<StorageInfo> = withContext(dispatchers.io) {
        try {
            val file = File(path.absolutePath)
            val total = if (file.exists()) file.totalSpace else 0L
            val free = if (file.exists()) file.freeSpace else 0L
            val used = total - free
            NexoResult.Success(
                StorageInfo(
                    totalSpace = total,
                    freeSpace = free,
                    usedSpace = used,
                    displayName = file.name,
                    path = file.absolutePath,
                    isPrimary = path.absolutePath == Environment.getExternalStorageDirectory().absolutePath
                )
            )
        } catch (e: Exception) {
            NexoResult.Error(e)
        }
    }

    override fun canWrite(path: FilePath): Boolean {
        val file = File(path.absolutePath)
        return file.canWrite()
    }

    override fun isRootRequired(path: FilePath): Boolean {
        val restrictedPaths = listOf("/system", "/data", "/dev", "/proc")
        return restrictedPaths.any { path.absolutePath.startsWith(it) }
    }

    fun getExternalStorageDirs(): List<StorageInfo> {
        val results = mutableListOf<StorageInfo>()
        val primary = Environment.getExternalStorageDirectory()
        if (primary.exists()) {
            results += StorageInfo(
                totalSpace = primary.totalSpace,
                freeSpace = primary.freeSpace,
                usedSpace = primary.totalSpace - primary.freeSpace,
                displayName = "Armazenamento Interno",
                path = primary.absolutePath,
                isPrimary = true
            )
        }
        val sm = context.getSystemService(Context.STORAGE_SERVICE) as? android.os.storage.StorageManager
        sm?.storageVolumes?.forEach { volume ->
            val path = volume.directory ?: return@forEach
            if (path.exists() && path.absolutePath != primary.absolutePath) {
                results += StorageInfo(
                    totalSpace = path.totalSpace,
                    freeSpace = path.freeSpace,
                    usedSpace = path.totalSpace - path.freeSpace,
                    displayName = volume.getDescription(context) ?: volume.uuid ?: "Armazenamento",
                    path = path.absolutePath,
                    isRemovable = volume.isRemovable
                )
            }
        }
        return results
    }

    fun getDefaultPath(): String {
        val primary = Environment.getExternalStorageDirectory()
        return primary?.absolutePath ?: "/storage/emulated/0"
    }

    private fun getMimeType(file: File): String? {
        val name = file.name
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "mp3" -> "audio/mpeg"
            "pdf" -> "application/pdf"
            "zip" -> "application/zip"
            "apk" -> "application/vnd.android.package-archive"
            else -> null
        }
    }
}
