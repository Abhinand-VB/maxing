package com.maxing.app.data

import com.maxing.app.domain.entity.UnlockSessionState
import com.maxing.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SessionRepositoryImpl : SessionRepository {
    private val _sessionState = MutableStateFlow(UnlockSessionState())
    private val mutex = Mutex()

    override fun getSessionState(): Flow<UnlockSessionState> {
        return _sessionState.asStateFlow()
    }

    override suspend fun updateSessionState(transform: suspend (UnlockSessionState) -> UnlockSessionState) {
        mutex.withLock {
            val newState = transform(_sessionState.value)
            _sessionState.value = newState
        }
    }
}
