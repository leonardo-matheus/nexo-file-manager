package com.nexo.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nexo.common.di.DispatcherProvider
import com.nexo.domain.model.SortOrder
import com.nexo.domain.model.ViewMode
import com.nexo.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore(name = "nexo_settings")

class LocalSettingsDataSource @Inject constructor(
    private val context: Context,
    private val dispatchers: DispatcherProvider
) : SettingsRepository {

    companion object Keys {
        val KEY_SORT_ORDER = stringPreferencesKey("sort_order")
        val KEY_VIEW_MODE = stringPreferencesKey("view_mode")
        val KEY_SHOW_HIDDEN = booleanPreferencesKey("show_hidden")
        val KEY_APP_LOCK = booleanPreferencesKey("app_lock")
    }

    override fun getSortOrder(): Flow<SortOrder> =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { prefs ->
                val name = prefs[KEY_SORT_ORDER] ?: "NAME_ASC"
                try {
                    SortOrder.valueOf(name)
                } catch (e: Exception) {
                    SortOrder.NAME_ASC
                }
            }

    override suspend fun setSortOrder(order: SortOrder) {
        context.dataStore.edit { it[KEY_SORT_ORDER] = order.name }
    }

    override fun getViewMode(): Flow<ViewMode> =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { prefs ->
                val name = prefs[KEY_VIEW_MODE] ?: "LIST"
                try {
                    ViewMode.valueOf(name)
                } catch (e: Exception) {
                    ViewMode.LIST
                }
            }

    override suspend fun setViewMode(mode: ViewMode) {
        context.dataStore.edit { it[KEY_VIEW_MODE] = mode.name }
    }

    override fun getShowHiddenFiles(): Flow<Boolean> =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_SHOW_HIDDEN] ?: false }

    override suspend fun setShowHiddenFiles(show: Boolean) {
        context.dataStore.edit { it[KEY_SHOW_HIDDEN] = show }
    }

    override fun isAppLockEnabled(): Flow<Boolean> =
        context.dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[KEY_APP_LOCK] ?: false }

    override suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_APP_LOCK] = enabled }
    }
}
