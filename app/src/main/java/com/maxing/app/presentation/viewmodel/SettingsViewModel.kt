package com.maxing.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxing.app.domain.entity.AppSettings
import com.maxing.app.system.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val useCases = ServiceLocator.settingsUseCases
    
    val settings: StateFlow<AppSettings> = useCases.getSettings().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings()
    )

    fun updateOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            useCases.updateSettings { it.copy(isOverlayEnabled = enabled) }
        }
    }

    fun updateRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            useCases.updateSettings { it.copy(isRemindersEnabled = enabled) }
        }
    }

    fun updateCollapseSeconds(seconds: Int) {
        viewModelScope.launch {
            useCases.updateSettings { it.copy(collapseAfterSeconds = seconds) }
        }
    }

    fun updateReminderInterval(minutes: Int) {
        viewModelScope.launch {
            useCases.updateSettings { it.copy(reminderIntervalMinutes = minutes) }
        }
    }
}
