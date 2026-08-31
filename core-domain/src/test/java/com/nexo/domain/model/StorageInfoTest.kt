package com.nexo.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class StorageInfoTest {

    @Test
    fun `usedPercentage calculates correctly`() {
        val info = StorageInfo(
            totalSpace = 1000,
            freeSpace = 300,
            usedSpace = 700,
            displayName = "Internal",
            path = "/storage"
        )
        assertEquals(70, info.usedPercentage)
    }

    @Test
    fun `freePercentage is complement of usedPercentage`() {
        val info = StorageInfo(
            totalSpace = 1000,
            freeSpace = 200,
            usedSpace = 800,
            displayName = "Internal",
            path = "/storage"
        )
        assertEquals(20, info.freePercentage)
    }

    @Test
    fun `usedPercentage handles zero total`() {
        val info = StorageInfo(
            totalSpace = 0,
            freeSpace = 0,
            usedSpace = 0,
            displayName = "Internal",
            path = "/storage"
        )
        assertEquals(0, info.usedPercentage)
    }

    @Test
    fun `storage values are stored correctly`() {
        val info = StorageInfo(
            totalSpace = 256L * 1024 * 1024 * 1024,
            freeSpace = 128L * 1024 * 1024 * 1024,
            usedSpace = 128L * 1024 * 1024 * 1024,
            displayName = "Internal Storage",
            path = "/storage/emulated/0",
            isPrimary = true,
            isRemovable = false
        )
        assertTrue(info.isPrimary)
        assertFalse(info.isRemovable)
        assertEquals("Internal Storage", info.displayName)
    }
}
