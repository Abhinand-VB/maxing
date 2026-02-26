package com.maxing.app.domain.entity

data class AppSettings(
    val isOverlayEnabled: Boolean = true,
    val isRemindersEnabled: Boolean = true,
    val collapseAfterSeconds: Int = 5,
    val reminderIntervalMinutes: Int = 15
)
