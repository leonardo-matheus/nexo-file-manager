package com.nexo.data.repository

import com.nexo.data.datasource.LocalSettingsDataSource
import com.nexo.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataSource: LocalSettingsDataSource
) : SettingsRepository by dataSource
