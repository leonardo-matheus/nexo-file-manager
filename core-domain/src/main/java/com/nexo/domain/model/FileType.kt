package com.nexo.domain.model

enum class FileType {
    FOLDER,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    ARCHIVE,
    APK,
    UNKNOWN;

    companion object {
        fun fromMimeType(mimeType: String?): FileType = when {
            mimeType == null || mimeType == "application/octet-stream" -> UNKNOWN
            mimeType.startsWith("image/") -> IMAGE
            mimeType.startsWith("video/") -> VIDEO
            mimeType.startsWith("audio/") -> AUDIO
            mimeType.startsWith("text/") || mimeType.contains("pdf") ||
                    mimeType.contains("document") || mimeType.contains("spreadsheet") ||
                    mimeType.contains("presentation") || mimeType.contains("msword") ||
                    mimeType.contains("officedocument") -> DOCUMENT
            mimeType.contains("zip") || mimeType.contains("rar") || mimeType.contains("7z") ||
                    mimeType.contains("tar") || mimeType.contains("gz") || mimeType.contains("bzip2") ||
                    mimeType.contains("compressed") -> ARCHIVE
            mimeType == "application/vnd.android.package-archive" -> APK
            else -> UNKNOWN
        }

        fun fromExtension(ext: String?): FileType = when (ext?.lowercase()) {
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "heic", "heif", "svg", "ico" -> IMAGE
            "mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "3gp", "m4v", "hevc" -> VIDEO
            "mp3", "wav", "flac", "aac", "ogg", "m4a", "opus", "wma", "alac" -> AUDIO
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "csv",
            "md", "odt", "ods", "odp" -> DOCUMENT
            "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "tgz", "tbz2" -> ARCHIVE
            "apk" -> APK
            else -> UNKNOWN
        }
    }
}
