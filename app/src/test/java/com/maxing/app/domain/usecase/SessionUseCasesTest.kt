package com.maxing.app.domain.usecase

import com.maxing.app.domain.entity.UnlockSessionState
import com.maxing.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeSessionRepository : SessionRepository {
    private val state = MutableStateFlow(UnlockSessionState())
    
    override fun getSessionState(): Flow<UnlockSessionState> = state.asStateFlow()

    override suspend fun updateSessionState(transform: suspend (UnlockSessionState) -> UnlockSessionState) {
        state.value = transform(state.value)
    }
}

class SessionUseCasesTest {
    private lateinit var repository: FakeSessionRepository
    private lateinit var useCases: SessionUseCases

    @Before
    fun setup() {
        repository = FakeSessionRepository()
        useCases = SessionUseCases(
            startUnlockSession = StartUnlockSession(repository),
            endUnlockSession = EndUnlockSession(repository),
            pauseRemindersForSession = PauseRemindersForSession(repository)
        )
    }

    @Test
    fun `startUnlockSession sets isActive to true and resets paused`() = runTest {
        repository.updateSessionState { it.copy(isPaused = true, isActive = false) }
        
        useCases.startUnlockSession()
        
        val currentState = repository.getSessionState().value
        assertTrue(currentState.isActive)
        assertFalse(currentState.isPaused)
        assertTrue(currentState.sessionStartTime > 0)
    }

    @Test
    fun `pauseRemindersForSession sets paused to true`() = runTest {
        useCases.startUnlockSession()
        useCases.pauseRemindersForSession()
        
        val currentState = repository.getSessionState().value
        assertTrue(currentState.isActive)
        assertTrue(currentState.isPaused)
    }

    @Test
    fun `endUnlockSession sets isActive to false`() = runTest {
        useCases.startUnlockSession()
        useCases.endUnlockSession()
        
        val currentState = repository.getSessionState().value
        assertFalse(currentState.isActive)
        assertFalse(currentState.isPaused)
    }
}
