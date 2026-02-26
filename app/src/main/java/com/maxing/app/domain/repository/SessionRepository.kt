package com.maxing.app.domain.repository

import com.maxing.app.domain.entity.UnlockSessionState
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getSessionState(): Flow<UnlockSessionState>
    suspend fun updateSessionState(transform: suspend (UnlockSessionState) -> UnlockSessionState)
}
