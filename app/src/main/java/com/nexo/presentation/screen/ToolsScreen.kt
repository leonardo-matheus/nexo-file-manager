package com.nexo.presentation.screen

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CopyAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nexo.ui.theme.*

@Composable
fun ToolsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ferramentas",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Root, sistema e memória",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 24.dp)
        )

        // Root status banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Emerald950),
            shape = NexoRadius
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(NexoRadius)
                        .background(Emerald950.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = Emerald400,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Root não disponível",
                        style = MaterialTheme.typography.titleLarge,
                        color = Emerald400,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Conceda acesso root para recursos avançados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Emerald400.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tools list
        val tools = listOf(
            ToolItem(
                icon = Icons.Filled.Security,
                label = "Apps do sistema",
                subLabel = "Visualizar e gerenciar apps",
                chipColor = Emerald950,
                iconTint = Emerald400
            ),
            ToolItem(
                icon = Icons.Filled.Memory,
                label = "Processos e RAM",
                subLabel = "Monitorar e encerrar processos",
                chipColor = Orange950,
                iconTint = Orange400
            ),
            ToolItem(
                icon = Icons.Filled.Cloud,
                label = "Analisador de armazenamento",
                subLabel = "Visão detalhada por categoria",
                chipColor = Indigo950,
                iconTint = Indigo400
            ),
            ToolItem(
                icon = Icons.Filled.CopyAll,
                label = "Localizar duplicados",
                subLabel = "Arquivos duplicados por hash",
                chipColor = Blue950,
                iconTint = Blue400
            ),
            ToolItem(
                icon = Icons.Filled.Lock,
                label = "Cofre privado",
                subLabel = "Protegido por biometria",
                chipColor = Rose950,
                iconTint = Rose400
            )
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = NexoRadius,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            tools.forEach { tool ->
                ToolRow(tool = tool, onClick = { /* TODO */ })
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private data class ToolItem(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val subLabel: String,
    val chipColor: Color,
    val iconTint: Color
)

@Composable
private fun ToolRow(tool: ToolItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(NexoRadius)
                .background(tool.chipColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = null,
                tint = tool.iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tool.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = tool.subLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
    }
}
