package com.nexo.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.nexo.domain.model.FilePath
import com.nexo.domain.model.SortOrder
import com.nexo.domain.model.ViewMode
import com.nexo.presentation.files.FilesUiState
import com.nexo.presentation.files.FilesViewModel
import com.nexo.ui.component.FileItemRow
import com.nexo.ui.component.FileTypeIcon
import com.nexo.ui.theme.*

@Composable
fun FilesScreen(
    categoryFilter: FileType? = null,
    onFileClick: (FileItem) -> Unit,
    onBackFromCategory: () -> Unit,
    onFileOpen: (FileItem) -> Unit = {},
    viewModel: FilesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var isFabOpen by remember { mutableStateOf(false) }

    val displayFiles = if (categoryFilter != null) {
        uiState.files.filter { it.fileType == categoryFilter }
    } else {
        uiState.filteredFiles
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Collect file open events
        androidx.compose.runtime.LaunchedEffect(Unit) {
            viewModel.openFileEvent.collect { file ->
                onFileOpen(file)
            }
        }

        // Top toolbar
        FilesTopBar(
            title = categoryFilter?.let { type ->
                when (type) {
                    FileType.IMAGE -> "Imagens"
                    FileType.VIDEO -> "Videos"
                    FileType.AUDIO -> "Audio"
                    FileType.DOCUMENT -> "Documentos"
                    FileType.ARCHIVE -> "Compactados"
                    FileType.APK -> "APKs"
                    else -> "Arquivos"
                }
            } ?: uiState.currentPath.name.ifEmpty { "Arquivos" },
            isSelectMode = uiState.isSelectMode,
            selectedCount = uiState.selectedCount,
            showBackButton = uiState.currentPath.absolutePath != "/storage/emulated/0" || categoryFilter != null,
            onBackClick = {
                if (categoryFilter != null) {
                    onBackFromCategory()
                } else {
                    viewModel.navigateUp()
                }
            },
            onSearchQueryChange = { searchQuery = it },
            searchQuery = searchQuery,
            onToggleSelectMode = {
                if (uiState.isSelectMode) viewModel.exitSelectMode()
                else viewModel.enterSelectMode()
            },
            onSortClick = {
                val current = uiState.sortOrder
                val next = when (current) {
                    SortOrder.NAME_ASC -> SortOrder.NAME_DESC
                    SortOrder.NAME_DESC -> SortOrder.DATE_ASC
                    SortOrder.DATE_ASC -> SortOrder.DATE_DESC
                    SortOrder.DATE_DESC -> SortOrder.SIZE_ASC
                    SortOrder.SIZE_ASC -> SortOrder.SIZE_DESC
                    SortOrder.SIZE_DESC -> SortOrder.TYPE_ASC
                    SortOrder.TYPE_ASC -> SortOrder.TYPE_DESC
                    SortOrder.TYPE_DESC -> SortOrder.NAME_ASC
                }
                viewModel.setSortOrder(next)
            },
            onViewModeToggle = {
                val newMode = if (uiState.viewMode == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST
                viewModel.setViewMode(newMode)
            },
            currentViewMode = uiState.viewMode
        )

        // Selection mode action bar
        if (uiState.isSelectMode) {
            SelectionActionBar(
                selectedCount = uiState.selectedCount,
                onSelectAll = { viewModel.selectAll() },
                onCopy = { viewModel.copySelectedFiles(uiState.currentPath) },
                onCut = { viewModel.cutSelectedFiles(uiState.currentPath) },
                onDelete = {
                    uiState.selectedFiles.firstOrNull()?.let { path ->
                        val file = FileItem(
                            name = path.substringAfterLast('/'),
                            path = path,
                            size = 0,
                            isDirectory = false,
                            lastModified = 0
                        )
                        viewModel.showDeleteDialog(file)
                    }
                },
                onClear = { viewModel.clearSelection() }
            )
        }

        // Breadcrumb path (only when not searching and not in category)
        if (searchQuery.isBlank() && categoryFilter == null && uiState.pathSegments.size > 1) {
            BreadcrumbPath(
                segments = uiState.pathSegments,
                onSegmentClick = { index -> viewModel.navigateToSegment(index) }
            )
        }

        // File list
        Box(modifier = Modifier.fillMaxSize()) {
            if (displayFiles.isEmpty() && !uiState.isLoading) {
                EmptyState(
                    query = searchQuery,
                    isCategory = categoryFilter != null
                )
            } else if (uiState.viewMode == ViewMode.GRID) {
                FileGridView(
                    files = displayFiles,
                    isSelectMode = uiState.isSelectMode,
                    selectedFiles = uiState.selectedFiles,
                    onFileClick = { file ->
                        if (uiState.isSelectMode) {
                            viewModel.toggleFileSelection(file)
                        } else {
                            viewModel.onFileClick(file)
                        }
                    },
                    onLongClick = { file ->
                        viewModel.onFileLongClick(file)
                    },
                    onMoreClick = { file -> onFileClick(file) }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(displayFiles) { _, file ->
                        FileItemRow(
                            file = file,
                            isSelected = uiState.selectedFiles.contains(file.path),
                            isSelectMode = uiState.isSelectMode,
                            onClick = {
                                if (uiState.isSelectMode) {
                                    viewModel.toggleFileSelection(file)
                                } else {
                                    viewModel.onFileClick(file)
                                }
                            },
                            onMoreClick = { onFileClick(file) }
                        )
                    }
                }
            }

            // FAB (only in non-select mode, non-category)
            if (!uiState.isSelectMode && categoryFilter == null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 88.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    AnimatedVisibility(visible = isFabOpen) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FabPill(
                                icon = Icons.Filled.CreateNewFolder,
                                label = "Nova pasta",
                                onClick = { viewModel.showCreateFolderDialog() }
                            )
                            FabPill(
                                icon = Icons.Filled.Add,
                                label = "Enviar arquivo",
                                onClick = { }
                            )
                        }
                    }
                    FloatingActionButton(
                        onClick = { isFabOpen = !isFabOpen },
                        containerColor = Indigo500,
                        contentColor = Color.White,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = if (isFabOpen) "Fechar" else "Novo",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionActionBar(
    selectedCount: Int,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onSelectAll) {
            Text("Selecionar tudo", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onCopy, shape = NexoRadius) {
            Text("Copiar")
        }
        OutlinedButton(onClick = onCut, shape = NexoRadius) {
            Text("Recortar")
        }
        OutlinedButton(
            onClick = onDelete,
            shape = NexoRadius,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Excluir")
        }
    }
}

@Composable
private fun FilesTopBar(
    title: String,
    isSelectMode: Boolean,
    selectedCount: Int,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    searchQuery: String,
    onToggleSelectMode: () -> Unit,
    onSortClick: () -> Unit,
    onViewModeToggle: () -> Unit,
    currentViewMode: ViewMode
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(NexoRadiusFull)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (isSelectMode) {
                    Text(
                        text = "$selectedCount selecionado(s)",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            if (isSelectMode) {
                IconButton(
                    onClick = onToggleSelectMode,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(NexoRadiusFull)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cancelar selecao",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onToggleSelectMode,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(NexoRadiusFull)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selecionar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Search bar + actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Buscar nesta pasta",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.weight(1f),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium
            )

            IconButton(onClick = onViewModeToggle) {
                Icon(
                    imageVector = if (currentViewMode == ViewMode.LIST) Icons.Filled.GridOn else Icons.Filled.Menu,
                    contentDescription = if (currentViewMode == ViewMode.LIST) "Modo grade" else "Modo lista",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(onClick = onSortClick) {
                Icon(
                    imageVector = Icons.Filled.Sort,
                    contentDescription = "Ordenar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun BreadcrumbPath(
    segments: List<Pair<String, FilePath>>,
    onSegmentClick: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        segments.forEachIndexed { index, (name, _) ->
            TextButton(
                onClick = { onSegmentClick(index) },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (index == segments.lastIndex)
                        Indigo400 else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontWeight = if (index == segments.lastIndex) FontWeight.Medium else FontWeight.Normal
                )
            }
            if (index < segments.lastIndex) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun FabPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(50),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Indigo400,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmptyState(query: String, isCategory: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isCategory) "Nenhum arquivo encontrado" else "Nenhum resultado",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FileGridView(
    files: List<FileItem>,
    isSelectMode: Boolean,
    selectedFiles: Set<String>,
    onFileClick: (FileItem) -> Unit,
    onLongClick: (FileItem) -> Unit,
    onMoreClick: (FileItem) -> Unit
) {
    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(files.size) { index ->
            val file = files[index]
            androidx.compose.material3.Card(
                onClick = { onFileClick(file) },
                modifier = Modifier
                    .aspectRatio(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = NexoRadius
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    FileTypeIcon(
                        fileType = file.fileType,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
