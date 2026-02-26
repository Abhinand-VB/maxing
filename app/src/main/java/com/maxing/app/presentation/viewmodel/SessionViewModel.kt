package com.maxing.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxing.app.domain.entity.UnlockSessionState
import com.maxing.app.system.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel : ViewModel() {
    private val useCases = ServiceLocator.sessionUseCases
    private val repository = ServiceLocator.sessionRepository
    
    val sessionState: StateFlow<UnlockSessionState> = repository.getSessionState().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UnlockSessionState()
    )

    fun pauseReminders() {
        viewModelScope.launch {
            useCases.pauseRemindersForSession()
        }
    }

    fun resumeReminders() {
        viewModelScope.launch {
            useCases.resumeRemindersForSession()
        }
    }
}
