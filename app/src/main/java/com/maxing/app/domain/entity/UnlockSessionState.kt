package com.maxing.app.domain.entity

data class UnlockSessionState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val sessionStartTime: Long = 0L
)
