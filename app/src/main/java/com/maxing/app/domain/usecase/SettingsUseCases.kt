package com.maxing.app.domain.usecase

import com.maxing.app.domain.entity.AppSettings
import com.maxing.app.domain.repository.SettingsRepository

class GetSettings(private val repository: SettingsRepository) {
    operator fun invoke() = repository.getSettings()
}

class UpdateSettings(private val repository: SettingsRepository) {
    suspend operator fun invoke(transform: suspend (AppSettings) -> AppSettings) {
        repository.updateSettings(transform)
    }
}

data class SettingsUseCases(
    val getSettings: GetSettings,
    val updateSettings: UpdateSettings
)
