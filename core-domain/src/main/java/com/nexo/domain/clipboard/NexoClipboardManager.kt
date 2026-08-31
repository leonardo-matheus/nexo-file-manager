package com.nexo.domain.clipboard

import com.nexo.domain.model.FilePath
import javax.inject.Inject
import javax.inject.Singleton

enum class ClipboardAction {
    COPY, CUT
}

data class ClipboardItem(
    val path: FilePath,
    val name: String,
    val isDirectory: Boolean
)

@Singleton
class NexoClipboardManager @Inject constructor() {
    private val _items = mutableListOf<ClipboardItem>()
    private var action: ClipboardAction = ClipboardAction.COPY

    val items: List<ClipboardItem> get() = _items.toList()
    val currentAction: ClipboardAction get() = action
    val hasItems: Boolean get() = _items.isNotEmpty()

    fun copy(items: List<ClipboardItem>) {
        _items.clear()
        _items.addAll(items)
        action = ClipboardAction.COPY
    }

    fun cut(items: List<ClipboardItem>) {
        _items.clear()
        _items.addAll(items)
        action = ClipboardAction.CUT
    }

    fun clear() {
        _items.clear()
    }
}
