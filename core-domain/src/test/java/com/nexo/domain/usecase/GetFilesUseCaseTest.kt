package com.nexo.domain.usecase

import app.cash.turbine.test
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FilePath
import com.nexo.domain.repository.FileRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetFilesUseCaseTest {

    private lateinit var repository: FileRepository
    private lateinit var useCase: GetFilesUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = GetFilesUseCase(repository)
    }

    @Test
    fun `invoke returns files from repository`() = runTest {
        val path = FilePath("local", "/storage/emulated/0")
        val files = listOf(
            FileItem("DCIM", "/storage/emulated/0/DCIM", 0, true, 0L),
            FileItem("file.txt", "/storage/emulated/0/file.txt", 100, false, 0L)
        )
        coEvery { repository.list(path) } returns flowOf(files)

        useCase(path).test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assertEquals("DCIM", result[0].name)
            awaitComplete()
        }
    }

    @Test
    fun `invoke calls repository with correct path`() = runTest {
        val path = FilePath("local", "/storage/emulated/0/DCIM")
        val files = emptyList<FileItem>()
        coEvery { repository.list(path) } returns flowOf(files)

        useCase(path).test {
            val result = awaitItem()
            assertTrue(result.isEmpty())
            awaitComplete()
        }

        coVerify(exactly = 1) { repository.list(path) }
    }

    @Test
    fun `invoke handles empty list`() = runTest {
        val path = FilePath("local", "/storage/emulated/0/Empty")
        coEvery { repository.list(path) } returns flowOf(emptyList())

        useCase(path).test {
            val result = awaitItem()
            assertTrue(result.isEmpty())
            awaitComplete()
        }
    }
}
