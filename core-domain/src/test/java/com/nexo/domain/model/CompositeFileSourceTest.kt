package com.nexo.domain.model

import com.nexo.domain.util.CompositeFileSource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CompositeFileSourceTest {
    @Test
    fun `resolveSource returns correct source by sourceId`() = runTest {
        val source1 = mockk<FileSource> {
            coEvery { this@mockk.sourceId } returns "local"
        }
        val source2 = mockk<FileSource> {
            coEvery { this@mockk.sourceId } returns "cloud"
        }
        val composite = CompositeFileSource(mapOf("local" to source1, "cloud" to source2))

        assertEquals("local", composite.resolveSource(FilePath(sourceId = "local", absolutePath = "/"))?.sourceId)
        assertEquals("cloud", composite.resolveSource(FilePath(sourceId = "cloud", absolutePath = "/"))?.sourceId)
    }

    @Test
    fun `resolveSource returns null for unknown sourceId`() = runTest {
        val source = mockk<FileSource> {
            coEvery { this@mockk.sourceId } returns "local"
        }
        val composite = CompositeFileSource(mapOf("local" to source))

        assertNull(composite.resolveSource(FilePath(sourceId = "unknown", absolutePath = "/")))
    }

    @Test
    fun `getAvailableSources returns all sources`() = runTest {
        val source1 = mockk<FileSource> {
            coEvery { this@mockk.sourceId } returns "local"
            coEvery { this@mockk.displayName } returns "Local"
        }
        val source2 = mockk<FileSource> {
            coEvery { this@mockk.sourceId } returns "cloud"
            coEvery { this@mockk.displayName } returns "Cloud"
        }
        val composite = CompositeFileSource(mapOf("local" to source1, "cloud" to source2))

        val sources = composite.getAvailableSources()
        assertEquals(2, sources.size)
    }
}
