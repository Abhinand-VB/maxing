package com.maxing.app.domain.usecase

import com.maxing.app.domain.repository.SessionRepository

class StartUnlockSession(private val repository: SessionRepository) {
    suspend operator fun invoke() {
        repository.updateSessionState { state ->
            state.copy(
                isActive = true,
                isPaused = false,
                sessionStartTime = System.currentTimeMillis()
            )
        }
    }
}

class EndUnlockSession(private val repository: SessionRepository) {
    suspend operator fun invoke() {
        repository.updateSessionState { state ->
            state.copy(
                isActive = false,
                isPaused = false
            )
        }
    }
}

class PauseRemindersForSession(private val repository: SessionRepository) {
    suspend operator fun invoke() {
        repository.updateSessionState { state ->
            state.copy(isPaused = true)
        }
    }
}

class ResumeRemindersForSession(private val repository: SessionRepository) {
    suspend operator fun invoke() {
        repository.updateSessionState { state ->
            state.copy(isPaused = false)
        }
    }
}

data class SessionUseCases(
    val startUnlockSession: StartUnlockSession,
    val endUnlockSession: EndUnlockSession,
    val pauseRemindersForSession: PauseRemindersForSession,
    val resumeRemindersForSession: ResumeRemindersForSession
)
