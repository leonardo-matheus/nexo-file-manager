package com.nexo.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexo.domain.model.FileType
import com.nexo.ui.theme.*

@Composable
fun FileTypeIcon(
    fileType: FileType,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val (bg, iconColor, icon) = when (fileType) {
        FileType.FOLDER -> Triple(Indigo950, Indigo400, Icons.Filled.Folder)
        FileType.IMAGE -> Triple(Teal950, Teal400, Icons.Filled.Image)
        FileType.VIDEO -> Triple(Rose950, Rose400, Icons.Filled.PlayArrow)
        FileType.AUDIO -> Triple(Amber950, Amber400, Icons.Filled.MusicNote)
        FileType.DOCUMENT -> Triple(Blue950, Blue400, Icons.Filled.Description)
        FileType.ARCHIVE -> Triple(Orange950, Orange400, Icons.Filled.FolderZip)
        FileType.APK -> Triple(Emerald950, Emerald400, Icons.Filled.Star)
        FileType.UNKNOWN -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Filled.Description
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}
