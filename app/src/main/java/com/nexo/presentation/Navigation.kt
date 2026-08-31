package com.nexo.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.nexo.presentation.files.FilesViewModel
import com.nexo.presentation.home.HomeViewModel
import com.nexo.presentation.screen.CloudScreen
import com.nexo.presentation.screen.FilesScreen
import com.nexo.presentation.screen.HomeScreen
import com.nexo.presentation.screen.ToolsScreen
import com.nexo.presentation.viewer.ImageViewerScreen
import com.nexo.presentation.viewer.VideoPlayerScreen
import com.nexo.ui.theme.*

@Composable
fun NexoNavigation() {
    val mainViewModel: MainViewModel = hiltViewModel()
    val appState by mainViewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Content area
            Box(modifier = Modifier.weight(1f)) {
                when (appState.currentTab) {
                    NexoRoute.Home -> {
                        val homeViewModel: HomeViewModel = hiltViewModel()
                        HomeScreen(
                            onNavigateToFiles = { category ->
                                mainViewModel.setTab(NexoRoute.Files)
                            },
                            onNavigateToCloud = {
                                mainViewModel.setTab(NexoRoute.Cloud)
                            },
                            onFileClick = { file ->
                                mainViewModel.showActionSheet(file)
                            },
                            viewModel = homeViewModel
                        )
                    }
                    NexoRoute.Files -> {
                        val filesViewModel: FilesViewModel = hiltViewModel()
                        FilesScreen(
                            categoryFilter = null,
                            onFileClick = { file ->
                                mainViewModel.showActionSheet(file)
                            },
                            onBackFromCategory = {
                                mainViewModel.setTab(NexoRoute.Home)
                            },
                            onFileOpen = { file ->
                                mainViewModel.openFile(file)
                            },
                            viewModel = filesViewModel
                        )
                    }
                    NexoRoute.Cloud -> CloudScreen()
                    NexoRoute.Tools -> ToolsScreen()
                }
            }

            // Bottom navigation
            NexoBottomNav(
                currentTab = appState.currentTab,
                onTabSelected = { mainViewModel.setTab(it) }
            )
        }

        // Viewer overlay (image/video)
        appState.navigateToViewer?.let { event ->
            when (event) {
                is ViewerNavEvent.OpenImage -> {
                    ImageViewerScreen(
                        filePath = event.filePath,
                        fileName = event.fileName,
                        onBack = { mainViewModel.onViewerNavigated() }
                    )
                }
                is com.nexo.presentation.ViewerNavEvent.OpenVideo -> {
                    VideoPlayerScreen(
                        filePath = event.filePath,
                        fileName = event.fileName,
                        onBack = { mainViewModel.onViewerNavigated() }
                    )
                }
            }
        }

        // Action sheet overlay
        androidx.compose.animation.AnimatedVisibility(
            visible = appState.actionSheetItem != null,
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut()
        ) {
            appState.actionSheetItem?.let { file ->
                ActionSheet(
                    file = file,
                    onDismiss = { mainViewModel.hideActionSheet() },
                    onAction = { action ->
                        mainViewModel.hideActionSheet()
                    }
                )
            }
        }
    }
}

@Composable
private fun NexoBottomNav(
    currentTab: NexoRoute,
    onTabSelected: (NexoRoute) -> Unit
) {
    val items = listOf(
        NavItem("Inicio", Icons.Filled.Home, NexoRoute.Home),
        NavItem("Arquivos", Icons.Filled.Folder, NexoRoute.Files),
        NavItem("Nuvem", Icons.Filled.Cloud, NexoRoute.Cloud),
        NavItem("Ferramentas", Icons.Filled.Star, NexoRoute.Tools)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentTab == item.route
                Column(
                    modifier = Modifier
                        .clip(NexoRadius)
                        .clickable { onTabSelected(item.route) }
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) Indigo400 else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Indigo400 else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
        }
    }
}

private data class NavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: NexoRoute
)
