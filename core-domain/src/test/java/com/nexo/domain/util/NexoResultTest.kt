package com.nexo.domain.util

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.IOException

class NexoResultTest {
    @Test
    fun `success creates correct result`() {
        val result = NexoResult.Success("test")
        assertTrue(result is NexoResult.Success)
        assertEquals("test", (result as NexoResult.Success).data)
    }

    @Test
    fun `error creates correct result with throwable`() {
        val result = NexoResult.Error(IllegalArgumentException("error message"))
        assertTrue(result is NexoResult.Error)
        assertEquals("error message", (result as NexoResult.Error).exception.message)
    }

    @Test
    fun `loading creates correct result`() {
        val result = NexoResult.Loading
        assertTrue(result is NexoResult.Loading)
    }

    @Test
    fun `map transforms success data`() {
        val result = NexoResult.Success(5)
        val mapped = result.map { it * 2 }
        assertTrue(mapped is NexoResult.Success)
        assertEquals(10, (mapped as NexoResult.Success).data)
    }

    @Test
    fun `map preserves error`() {
        val result: NexoResult<Int> = NexoResult.Error(IOException("fail"))
        val mapped = result.map { it * 2 }
        assertTrue(mapped is NexoResult.Error)
    }

    @Test
    fun `onSuccess executes for success`() {
        val result = NexoResult.Success("hello")
        var executed = false
        result.onSuccess { executed = true }
        assertTrue(executed)
    }

    @Test
    fun `onSuccess does not execute for error`() {
        val result = NexoResult.Error(IOException("fail"))
        var executed = false
        result.onSuccess { executed = true }
        assertFalse(executed)
    }

    @Test
    fun `onError executes for error`() {
        val result = NexoResult.Error(IllegalStateException("fail"))
        var executed = false
        result.onError { executed = true }
        assertTrue(executed)
    }

    @Test
    fun `onError does not execute for success`() {
        val result = NexoResult.Success("hello")
        var executed = false
        result.onError { executed = true }
        assertFalse(executed)
    }
}
