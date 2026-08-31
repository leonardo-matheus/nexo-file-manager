package com.nexo.domain.usecase

import com.nexo.domain.model.FilePath
import com.nexo.domain.model.StorageInfo
import com.nexo.domain.repository.FileRepository
import com.nexo.domain.util.NexoResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException

class GetStorageInfoUseCaseTest {
    private lateinit var repository: FileRepository
    private lateinit var useCase: GetStorageInfoUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = GetStorageInfoUseCase(repository)
    }

    @Test
    fun `invoke returns success with storage info`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0")
        val info = StorageInfo(
            totalSpace = 128_000_000_000L,
            freeSpace = 64_000_000_000L,
            usedSpace = 64_000_000_000L,
            displayName = "Internal",
            path = "/storage/emulated/0",
            isPrimary = true
        )
        coEvery { repository.getStorageInfo(path) } returns NexoResult.Success(info)

        val result = useCase(path)

        assertTrue(result is NexoResult.Success)
        assertEquals(128_000_000_000L, (result as NexoResult.Success).data.totalSpace)
        assertEquals(64_000_000_000L, result.data.freeSpace)
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0")
        coEvery { repository.getStorageInfo(path) } returns NexoResult.Error(IllegalArgumentException("Permission denied"))

        val result = useCase(path)

        assertTrue(result is NexoResult.Error)
    }
}

class CreateDirectoryUseCaseTest {
    private lateinit var repository: FileRepository
    private lateinit var useCase: CreateDirectoryUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = CreateDirectoryUseCase(repository)
    }

    @Test
    fun `invoke creates directory successfully`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0")
        val resolved = FilePath(absolutePath = "/storage/emulated/0/NewFolder")
        coEvery { repository.createDirectory(resolved) } returns NexoResult.Success(
            com.nexo.domain.model.FileItem(
                name = "NewFolder",
                path = resolved.absolutePath,
                size = 0,
                isDirectory = true,
                lastModified = System.currentTimeMillis()
            )
        )

        val result = useCase(path, "NewFolder")

        assertTrue(result is NexoResult.Success)
        coVerify { repository.createDirectory(resolved) }
    }

    @Test
    fun `invoke returns error on failure`() = runTest {
        val path = FilePath(absolutePath = "/invalid/path")
        val resolved = FilePath(absolutePath = "/invalid/path/NewFolder")
        coEvery { repository.createDirectory(resolved) } returns NexoResult.Error(IOException("Path not found"))

        val result = useCase(path, "NewFolder")

        assertTrue(result is NexoResult.Error)
    }
}

class DeleteItemUseCaseTest {
    private lateinit var repository: FileRepository
    private lateinit var useCase: DeleteItemUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = DeleteItemUseCase(repository)
    }

    @Test
    fun `invoke deletes item successfully`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0/file.txt")
        coEvery { repository.delete(path) } returns NexoResult.Success(Unit)

        val result = useCase(path)

        assertTrue(result is NexoResult.Success)
        coVerify { repository.delete(path) }
    }
}

class RenameItemUseCaseTest {
    private lateinit var repository: FileRepository
    private lateinit var useCase: RenameItemUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = RenameItemUseCase(repository)
    }

    @Test
    fun `invoke renames file successfully`() = runTest {
        val path = FilePath(absolutePath = "/storage/emulated/0/old.txt")
        coEvery { repository.rename(path, "new.txt") } returns NexoResult.Success(
            com.nexo.domain.model.FileItem(
                name = "new.txt",
                path = "/storage/emulated/0/new.txt",
                size = 1024L,
                isDirectory = false,
                lastModified = System.currentTimeMillis()
            )
        )

        val result = useCase(path, "new.txt")

        assertTrue(result is NexoResult.Success)
        coVerify { repository.rename(path, "new.txt") }
    }
}

class MoveItemUseCaseTest {
    private lateinit var repository: FileRepository
    private lateinit var useCase: MoveItemUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = MoveItemUseCase(repository)
    }

    @Test
    fun `invoke moves file successfully`() = runTest {
        val from = FilePath(absolutePath = "/storage/emulated/0/file.txt")
        val to = FilePath(absolutePath = "/storage/emulated/0/Backup/file.txt")
        coEvery { repository.move(from, to) } returns NexoResult.Success(Unit)

        val result = useCase(from, to)

        assertTrue(result is NexoResult.Success)
        coVerify { repository.move(from, to) }
    }
}

class CopyItemUseCaseTest {
    private lateinit var repository: FileRepository
    private lateinit var useCase: CopyItemUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = CopyItemUseCase(repository)
    }

    @Test
    fun `invoke copies file successfully`() = runTest {
        val from = FilePath(absolutePath = "/storage/emulated/0/file.txt")
        val to = FilePath(absolutePath = "/storage/emulated/0/Copy/file.txt")
        coEvery { repository.copy(from, to) } returns NexoResult.Success(Unit)

        val result = useCase(from, to)

        assertTrue(result is NexoResult.Success)
        coVerify { repository.copy(from, to) }
    }
}
