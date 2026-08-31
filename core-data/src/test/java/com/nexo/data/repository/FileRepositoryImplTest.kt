package com.nexo.data.repository

import com.nexo.common.di.DispatcherProvider
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.util.NexoResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException

class FileRepositoryImplTest {
    private lateinit var localDataSource: com.nexo.data.datasource.LocalFileDataSource
    private lateinit var dispatchers: DispatcherProvider
    private lateinit var repository: FileRepositoryImpl

    @BeforeEach
    fun setup() {
        localDataSource = mockk(relaxed = true)
        dispatchers = mockk()
        repository = FileRepositoryImpl(localDataSource, dispatchers)
    }

    @Test
    fun `getItem returns success with file item`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0/test.txt")
        val item = FileItem(
            name = "test.txt",
            path = "/storage/emulated/0/test.txt",
            size = 1024L,
            isDirectory = false,
            lastModified = System.currentTimeMillis()
        )
        coEvery { localDataSource.getItem(path) } returns NexoResult.Success(item)

        val result = repository.getItem(path)

        assertTrue(result is NexoResult.Success)
        assertEquals("test.txt", (result as NexoResult.Success).data.name)
    }

    @Test
    fun `list delegates to local source`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0")
        coEvery { localDataSource.list(path) } returns kotlinx.coroutines.flow.flowOf(emptyList())

        val result = repository.list(path).first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `getStorageInfo delegates to local source`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0")
        val info = StorageInfo(
            totalSpace = 256_000_000_000L,
            freeSpace = 128_000_000_000L,
            usedSpace = 128_000_000_000L,
            displayName = "Internal",
            path = "/storage/emulated/0",
            isPrimary = true
        )
        coEvery { localDataSource.getStorageInfo(path) } returns NexoResult.Success(info)

        val result = repository.getStorageInfo(path)

        assertTrue(result is NexoResult.Success)
        assertEquals(256_000_000_000L, (result as NexoResult.Success).data.totalSpace)
    }

    @Test
    fun `delete delegates to local source`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0/file.txt")
        coEvery { localDataSource.delete(path) } returns NexoResult.Success(Unit)

        val result = repository.delete(path)

        assertTrue(result is NexoResult.Success)
    }

    @Test
    fun `createDirectory delegates to local source`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0/NewFolder")
        coEvery { localDataSource.createDirectory(path) } returns NexoResult.Success(
            FileItem(
                name = "NewFolder",
                path = "/storage/emulated/0/NewFolder",
                size = 0,
                isDirectory = true,
                lastModified = System.currentTimeMillis()
            )
        )

        val result = repository.createDirectory(path)

        assertTrue(result is NexoResult.Success)
    }

    @Test
    fun `rename delegates to local source`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0/old.txt")
        coEvery { localDataSource.rename(path, "new.txt") } returns NexoResult.Success(
            FileItem(
                name = "new.txt",
                path = "/storage/emulated/0/new.txt",
                size = 1024L,
                isDirectory = false,
                lastModified = System.currentTimeMillis()
            )
        )

        val result = repository.rename(path, "new.txt")

        assertTrue(result is NexoResult.Success)
    }

    @Test
    fun `move delegates to local source`() = runTest {
        val from = FilePath(absolutePath = "/storage/emulated/0/file.txt")
        val to = FilePath(absolutePath = "/storage/emulated/0/Backup/file.txt")
        coEvery { localDataSource.move(from, to) } returns NexoResult.Success(Unit)

        val result = repository.move(from, to)

        assertTrue(result is NexoResult.Success)
    }

    @Test
    fun `copy delegates to local source`() = runTest {
        val from = FilePath(absolutePath = "/storage/emulated/0/file.txt")
        val to = FilePath(absolutePath = "/storage/emulated/0/Copy/file.txt")
        coEvery { localDataSource.copy(from, to) } returns NexoResult.Success(Unit)

        val result = repository.copy(from, to)

        assertTrue(result is NexoResult.Success)
    }
}
