package com.maxing.app.system

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import com.maxing.app.domain.entity.AppSettings
import com.maxing.app.presentation.OverlayActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MaxingForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var notificationHelper: NotificationHelper
    private var reminderJob: Job? = null
    
    private val sessionUseCases by lazy { ServiceLocator.sessionUseCases }
    private val settingsUseCases by lazy { ServiceLocator.settingsUseCases }
    private val sessionRepository by lazy { ServiceLocator.sessionRepository }

    private var currentSettings = AppSettings()

    // Dynamically registered receiver for SCREEN_OFF and USER_PRESENT
    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    serviceScope.launch {
                        sessionUseCases.endUnlockSession()
                        // Ensure Overlay is closed when screen turns off
                        OverlayActivity.closeOverlay()
                    }
                }
                Intent.ACTION_USER_PRESENT -> {
                    serviceScope.launch {
                        sessionUseCases.startUnlockSession()
                        if (currentSettings.isOverlayEnabled) {
                            OverlayActivity.start(this@MaxingForegroundService)
                        }
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
        
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenStateReceiver, filter)

        startForeground(NotificationHelper.PERSISTENT_NOTIFICATION_ID, notificationHelper.buildPersistentNotification(false))

        serviceScope.launch {
            settingsUseCases.getSettings().collectLatest { settings ->
                currentSettings = settings
            }
        }

        serviceScope.launch {
            sessionRepository.getSessionState().collectLatest { state ->
                val notification = notificationHelper.buildPersistentNotification(state.isPaused)
                startForeground(NotificationHelper.PERSISTENT_NOTIFICATION_ID, notification)

                handleReminderJob(state.isActive, state.isPaused, state.sessionStartTime)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            NotificationHelper.ACTION_PAUSE -> {
                serviceScope.launch {
                    sessionUseCases.pauseRemindersForSession()
                }
            }
            NotificationHelper.ACTION_RESUME -> {
                serviceScope.launch {
                    sessionUseCases.resumeRemindersForSession()
                    // Restart timer dynamically by forcing handleReminderJob via state collect
                }
            }
        }
        return START_STICKY
    }

    private fun handleReminderJob(isActive: Boolean, isPaused: Boolean, sessionStartTime: Long) {
        reminderJob?.cancel()
        reminderJob = null

        if (isActive && !isPaused && currentSettings.isRemindersEnabled) {
            reminderJob = serviceScope.launch {
                while (true) {
                    val intervalMs = currentSettings.reminderIntervalMinutes * 60 * 1000L
                    delay(intervalMs)
                    notificationHelper.processReminderNotification(sessionStartTime)
                }
            }
        } else {
            notificationHelper.dismissReminder()
        }
    }

    override fun onDestroy() {
        unregisterReceiver(screenStateReceiver)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
