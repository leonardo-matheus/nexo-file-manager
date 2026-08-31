package com.nexo.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nexo.domain.model.FileItem
import com.nexo.domain.model.FileType
import com.nexo.ui.component.FileItemRow
import com.nexo.presentation.home.HomeUiState
import com.nexo.presentation.home.HomeViewModel
import com.nexo.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToFiles: (category: FileType?) -> Unit,
    onNavigateToCloud: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp)
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(500))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(4.dp))
                HomeHeader()
                Spacer(modifier = Modifier.height(20.dp))

                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(600, delayMillis = 100)) +
                            scaleIn(initialScale = 0.95f, animationSpec = androidx.compose.animation.core.tween(600, delayMillis = 100))
                ) {
                    StorageCard(
                        usedPercent = uiState.storageUsedPercent,
                        freeBytes = uiState.storageFreeBytes,
                        totalBytes = uiState.storageTotalBytes,
                        displayName = uiState.storageName
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))

                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(500, delayMillis = 200))
                ) {
                    QuickAccessSection(onNavigateToFiles = onNavigateToFiles)
                }
                Spacer(modifier = Modifier.height(20.dp))

                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(500, delayMillis = 300))
                ) {
                    ConnectedServicesSection(onNavigateToCloud = onNavigateToCloud)
                }
                Spacer(modifier = Modifier.height(20.dp))

                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(500, delayMillis = 400))
                ) {
                    RecentFilesSection(
                        recentFiles = uiState.recentFiles,
                        onFileClick = onFileClick,
                        onNavigateToFiles = onNavigateToFiles
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Olá,",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                text = "Nexo",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(40.dp)
                    .clip(NexoRadiusFull)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Buscar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(40.dp)
                    .clip(NexoRadiusFull)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Configurações",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAccessSection(onNavigateToFiles: (FileType?) -> Unit) {
    Text(
        text = "Acesso rápido",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 14.dp)
    )

    val categories = listOf(
        FileType.IMAGE to "Imagens",
        FileType.VIDEO to "Vídeos",
        FileType.AUDIO to "Áudio",
        FileType.DOCUMENT to "Documentos",
        FileType.ARCHIVE to "Compactados",
        FileType.APK to "APKs"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        categories.chunked(3).forEach { rowCategories ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCategories.forEach { (type, label) ->
                    QuickAccessCard(
                        fileType = type,
                        label = label,
                        onClick = { onNavigateToFiles(type) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectedServicesSection(onNavigateToCloud: () -> Unit) {
    Text(
        text = "Conectado",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 14.dp)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ConnectedServiceCard(
            icon = Icons.Filled.Cloud,
            label = "Google Drive",
            subLabel = "Conecte para acessar",
            iconTint = Blue400,
            iconBg = Blue950,
            modifier = Modifier.weight(1f),
            onClick = onNavigateToCloud
        )
        ConnectedServiceCard(
            icon = Icons.Filled.Lock,
            label = "Rede",
            subLabel = "FTP, SFTP, SMB",
            iconTint = Teal400,
            iconBg = Teal950,
            modifier = Modifier.weight(1f),
            onClick = onNavigateToCloud
        )
    }
}

@Composable
private fun RecentFilesSection(
    recentFiles: List<FileItem>,
    onFileClick: (FileItem) -> Unit,
    onNavigateToFiles: (FileType?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Recentes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        androidx.compose.material3.TextButton(onClick = { onNavigateToFiles(null) }) {
            Text(
                text = "Ver tudo",
                style = MaterialTheme.typography.labelLarge,
                color = Indigo400
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Indigo400,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = NexoRadiusLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        if (recentFiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhum arquivo recente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            recentFiles.take(5).forEach { file ->
                FileItemRow(
                    file = file,
                    onClick = { onFileClick(file) },
                    onMoreClick = { onFileClick(file) }
                )
            }
        }
    }
}

@Composable
private fun StorageCard(
    usedPercent: Int,
    freeBytes: Long,
    totalBytes: Long,
    displayName: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = NexoRadiusLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(NexoRadius)
                        .background(Indigo950),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Storage,
                        contentDescription = null,
                        tint = Indigo400,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    val freeGB = freeBytes / (1024 * 1024 * 1024)
                    val totalGB = totalBytes / (1024 * 1024 * 1024)
                    Text(
                        text = "$freeGB GB livres de $totalGB GB",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Storage bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(NexoRadius)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(usedPercent / 100f)
                        .fillMaxSize()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(Teal500, Blue500)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf(
                    Teal500 to "Sistema",
                    Blue500 to "Apps",
                    Rose500 to "Midia",
                    Amber500 to "Downloads"
                ).forEach { (color, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(NexoRadiusFull)
                                .background(color)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    fileType: FileType,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = when (fileType) {
        FileType.IMAGE -> Teal950
        FileType.VIDEO -> Rose950
        FileType.AUDIO -> Amber950
        FileType.DOCUMENT -> Blue950
        FileType.ARCHIVE -> Orange950
        FileType.APK -> Emerald950
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val cardIconTint = when (fileType) {
        FileType.IMAGE -> Teal400
        FileType.VIDEO -> Rose400
        FileType.AUDIO -> Amber400
        FileType.DOCUMENT -> Blue400
        FileType.ARCHIVE -> Orange400
        FileType.APK -> Emerald400
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val cardIcon = when (fileType) {
        FileType.IMAGE -> Icons.Filled.Image
        FileType.VIDEO -> Icons.Filled.PlayArrow
        FileType.AUDIO -> Icons.Filled.MusicNote
        FileType.DOCUMENT -> Icons.Filled.Description
        FileType.ARCHIVE -> Icons.Filled.FolderZip
        FileType.APK -> Icons.Filled.Star
        else -> Icons.Filled.Star
    }

    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = NexoRadiusLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(NexoRadius)
                    .background(cardBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = cardIcon,
                    contentDescription = null,
                    tint = cardIconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ConnectedServiceCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subLabel: String,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = NexoRadiusLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(NexoRadius)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}