package com.nexo.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class FilePathTest {

    @Test
    fun `name returns last segment`() {
        val path = FilePath("local", "/storage/emulated/0/DCIM/Camera")
        assertEquals("Camera", path.name)
    }

    @Test
    fun `name returns empty for root`() {
        val path = FilePath("local", "/")
        assertEquals("", path.name)
    }

    @Test
    fun `name returns empty for empty path`() {
        val path = FilePath("local", "")
        assertEquals("", path.name)
    }

    @Test
    fun `parent returns path minus last segment`() {
        val path = FilePath("local", "/storage/emulated/0/DCIM")
        val parent = path.parent
        assertEquals("/storage/emulated/0", parent.absolutePath)
        assertEquals("local", parent.sourceId)
    }

    @Test
    fun `isRoot returns true for slash`() {
        assertTrue(FilePath("local", "/").isRoot)
    }

    @Test
    fun `isRoot returns true for empty`() {
        assertTrue(FilePath("local", "").isRoot)
    }

    @Test
    fun `isRoot returns false for subdirectory`() {
        assertFalse(FilePath("local", "/storage/emulated/0").isRoot)
    }

    @Test
    fun `resolve navigates into subdirectory`() {
        val path = FilePath("local", "/storage/emulated/0")
        val resolved = path.resolve("DCIM")
        assertEquals("/storage/emulated/0/DCIM", resolved.absolutePath)
    }

    @Test
    fun `resolve handles absolute path`() {
        val path = FilePath("local", "/storage/emulated/0")
        val resolved = path.resolve("/system")
        assertEquals("/system", resolved.absolutePath)
    }

    @Test
    fun `resolve handles parent directory`() {
        val path = FilePath("local", "/storage/emulated/0/DCIM")
        val resolved = path.resolve("..")
        assertEquals("/storage/emulated/0", resolved.absolutePath)
    }

    @Test
    fun `resolve handles root directory`() {
        val path = FilePath("local", "")
        val resolved = path.resolve("storage")
        assertEquals("/storage", resolved.absolutePath)
    }

    @Test
    fun `toString includes sourceId`() {
        val path = FilePath("local", "/storage/emulated/0")
        assertEquals("[local]/storage/emulated/0", path.toString())
    }
}
