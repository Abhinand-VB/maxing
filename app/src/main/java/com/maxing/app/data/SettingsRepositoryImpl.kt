package com.maxing.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.maxing.app.domain.entity.AppSettings
import com.maxing.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    companion object {
        val KEY_OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val KEY_REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val KEY_COLLAPSE_SECONDS = intPreferencesKey("collapse_seconds")
        val KEY_REMINDER_INTERVAL_MINUTES = intPreferencesKey("reminder_interval_minutes")
    }

    override fun getSettings(): Flow<AppSettings> {
        return context.settingsDataStore.data.map { preferences ->
            AppSettings(
                isOverlayEnabled = preferences[KEY_OVERLAY_ENABLED] ?: true,
                isRemindersEnabled = preferences[KEY_REMINDERS_ENABLED] ?: true,
                collapseAfterSeconds = preferences[KEY_COLLAPSE_SECONDS] ?: 5,
                reminderIntervalMinutes = preferences[KEY_REMINDER_INTERVAL_MINUTES] ?: 15
            )
        }
    }

    override suspend fun updateSettings(transform: suspend (AppSettings) -> AppSettings) {
        context.settingsDataStore.edit { preferences ->
            val currentSettings = AppSettings(
                isOverlayEnabled = preferences[KEY_OVERLAY_ENABLED] ?: true,
                isRemindersEnabled = preferences[KEY_REMINDERS_ENABLED] ?: true,
                collapseAfterSeconds = preferences[KEY_COLLAPSE_SECONDS] ?: 5,
                reminderIntervalMinutes = preferences[KEY_REMINDER_INTERVAL_MINUTES] ?: 15
            )
            val newSettings = transform(currentSettings)
            preferences[KEY_OVERLAY_ENABLED] = newSettings.isOverlayEnabled
            preferences[KEY_REMINDERS_ENABLED] = newSettings.isRemindersEnabled
            preferences[KEY_COLLAPSE_SECONDS] = newSettings.collapseAfterSeconds
            preferences[KEY_REMINDER_INTERVAL_MINUTES] = newSettings.reminderIntervalMinutes
        }
    }
}
