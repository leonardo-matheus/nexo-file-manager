package com.nexo.common.util

import java.io.File

fun Long.formatSize(): String {
    if (this <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var size = this.toDouble()
    var index = 0
    while (size >= 1024 && index < units.size - 1) {
        size /= 1024.0
        index++
    }
    return String.format("%.1f %s", size, units[index])
}

fun File.isHiddenFile(): Boolean = name.startsWith(".")
