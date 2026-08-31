package com.nexo.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class FileTypeTest {

    @Test
    fun `fromExtension detects image types`() {
        assertEquals(FileType.IMAGE, FileType.fromExtension("jpg"))
        assertEquals(FileType.IMAGE, FileType.fromExtension("png"))
        assertEquals(FileType.IMAGE, FileType.fromExtension("webp"))
        assertEquals(FileType.IMAGE, FileType.fromExtension("heic"))
    }

    @Test
    fun `fromExtension detects video types`() {
        assertEquals(FileType.VIDEO, FileType.fromExtension("mp4"))
        assertEquals(FileType.VIDEO, FileType.fromExtension("mkv"))
        assertEquals(FileType.VIDEO, FileType.fromExtension("webm"))
    }

    @Test
    fun `fromExtension detects audio types`() {
        assertEquals(FileType.AUDIO, FileType.fromExtension("mp3"))
        assertEquals(FileType.AUDIO, FileType.fromExtension("flac"))
        assertEquals(FileType.AUDIO, FileType.fromExtension("aac"))
    }

    @Test
    fun `fromExtension detects document types`() {
        assertEquals(FileType.DOCUMENT, FileType.fromExtension("pdf"))
        assertEquals(FileType.DOCUMENT, FileType.fromExtension("docx"))
        assertEquals(FileType.DOCUMENT, FileType.fromExtension("xlsx"))
        assertEquals(FileType.DOCUMENT, FileType.fromExtension("txt"))
    }

    @Test
    fun `fromExtension detects archive types`() {
        assertEquals(FileType.ARCHIVE, FileType.fromExtension("zip"))
        assertEquals(FileType.ARCHIVE, FileType.fromExtension("rar"))
        assertEquals(FileType.ARCHIVE, FileType.fromExtension("7z"))
        assertEquals(FileType.ARCHIVE, FileType.fromExtension("tar.gz"))
    }

    @Test
    fun `fromExtension detects apk`() {
        assertEquals(FileType.APK, FileType.fromExtension("apk"))
    }

    @Test
    fun `fromExtension returns unknown for empty`() {
        assertEquals(FileType.UNKNOWN, FileType.fromExtension(null))
        assertEquals(FileType.UNKNOWN, FileType.fromExtension(""))
        assertEquals(FileType.UNKNOWN, FileType.fromExtension("xyz"))
    }

    @Test
    fun `fromExtension is case insensitive`() {
        assertEquals(FileType.IMAGE, FileType.fromExtension("JPG"))
        assertEquals(FileType.IMAGE, FileType.fromExtension("PNG"))
        assertEquals(FileType.DOCUMENT, FileType.fromExtension("PDF"))
    }
}
