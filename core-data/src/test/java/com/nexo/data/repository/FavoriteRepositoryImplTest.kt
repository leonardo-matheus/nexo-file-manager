package com.nexo.data.repository

import com.nexo.common.di.DispatcherProvider
import com.nexo.data.db.dao.FavoriteDao
import com.nexo.data.db.entity.toDomain
import com.nexo.data.db.entity.toEntity
import com.nexo.domain.model.FavoriteItem
import com.nexo.domain.model.FileType
import com.nexo.domain.repository.FavoriteRepository
import com.nexo.domain.util.NexoResult
import io.mockk.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FavoriteRepositoryImplTest {

    private lateinit var dao: FavoriteDao
    private lateinit var dispatchers: DispatcherProvider
    private lateinit var repository: FavoriteRepository

    @BeforeEach
    fun setup() {
        dao = mockk()
        dispatchers = mockk()
        repository = FavoriteRepositoryImpl(dao, dispatchers)
        mockkStatic("kotlinx.coroutines.flow.Flow")
    }

    @Test
    fun `addFavorite returns success with id`() = runTest {
        val item = FavoriteItem(name = "test.jpg", path = "/test.jpg", fileType = FileType.IMAGE)
        coEvery { dao.insertFavorite(any()) } returns 42L

        val result = repository.addFavorite(item)
        assertTrue(result is NexoResult.Success)
        assertEquals(42L, (result as NexoResult.Success).data)
    }

    @Test
    fun `addFavorite returns error on exception`() = runTest {
        val item = FavoriteItem(name = "test.jpg", path = "/test.jpg", fileType = FileType.IMAGE)
        coEvery { dao.insertFavorite(any()) } throws RuntimeException("DB error")

        val result = repository.addFavorite(item)
        assertTrue(result is NexoResult.Error)
    }

    @Test
    fun `getAllFavorites maps entities to domain`() = runTest {
        val entity = com.nexo.data.db.entity.FavoriteEntity(
            id = 1,
            name = "test.jpg",
            path = "/test.jpg",
            sourceId = "local",
            fileTypeOrdinal = FileType.IMAGE.ordinal,
            addedAt = 1000L
        )
        val flow = MutableSharedFlow<List<com.nexo.data.db.entity.FavoriteEntity>>(replay = 1)
        coEvery { dao.getAllFavorites() } returns flow
        flow.tryEmit(listOf(entity))

        val favorites = repository.getAllFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals("test.jpg", favorites[0].name)
        assertEquals(FileType.IMAGE, favorites[0].fileType)
    }

    @Test
    fun `removeFavorite returns success`() = runTest {
        coEvery { dao.deleteFavoriteByPath("/test.jpg") } answers { }

        val result = repository.removeFavorite("/test.jpg")
        assertTrue(result is NexoResult.Success)
    }

    @Test
    fun `isFavorite returns true when exists`() = runTest {
        coEvery { dao.exists("/test.jpg") } returns true

        assertTrue(repository.isFavorite("/test.jpg"))
    }

    @Test
    fun `isFavorite returns false when not exists`() = runTest {
        coEvery { dao.exists("/test.jpg") } returns false

        assertFalse(repository.isFavorite("/test.jpg"))
    }
}
