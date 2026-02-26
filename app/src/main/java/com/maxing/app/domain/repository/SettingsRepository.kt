package com.maxing.app.domain.repository

import com.maxing.app.domain.entity.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettings(): Flow<AppSettings>
    suspend fun updateSettings(transform: suspend (AppSettings) -> AppSettings)
}
