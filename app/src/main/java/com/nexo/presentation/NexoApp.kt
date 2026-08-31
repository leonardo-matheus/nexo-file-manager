package com.nexo.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.nexo.common.permission.PermissionManager
import com.nexo.presentation.permissions.PermissionsScreen
import com.nexo.ui.theme.NexoTheme

@Composable
fun NexoApp() {
    NexoTheme {
        val context = LocalContext.current
        var hasPermissions by remember {
            mutableStateOf(PermissionManager.hasStoragePermissions(context))
        }

        if (!hasPermissions) {
            PermissionsScreen(onPermissionsGranted = { hasPermissions = true })
        } else {
            NexoNavigation()
        }
    }
}
