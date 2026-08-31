package com.nexo.presentation.permissions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nexo.common.permission.PermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class PermissionsUiState(
    val hasPermissions: Boolean = false
)

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PermissionsUiState())
    val uiState: StateFlow<PermissionsUiState> = _uiState

    fun checkPermissions() {
        val hasPermissions = PermissionManager.hasStoragePermissions(application)
        _uiState.value = PermissionsUiState(hasPermissions = hasPermissions)
    }
}
