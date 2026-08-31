package com.nexo.presentation

sealed interface ViewerNavEvent {
    data class OpenImage(val filePath: String, val fileName: String) : ViewerNavEvent
    data class OpenVideo(val filePath: String, val fileName: String) : ViewerNavEvent
}
