package com.maxing.app.system

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.maxing.app.presentation.MainActivity

class NotificationHelper(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_ID_PERSISTENT = "maxing_persistent_channel"
        const val CHANNEL_ID_REMINDERS = "maxing_reminders_channel"
        
        const val PERSISTENT_NOTIFICATION_ID = 1
        const val REMINDER_NOTIFICATION_ID = 2

        const val ACTION_PAUSE = "com.maxing.app.ACTION_PAUSE"
        const val ACTION_RESUME = "com.maxing.app.ACTION_RESUME"
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val persistentChannel = NotificationChannel(
                CHANNEL_ID_PERSISTENT,
                "Persistent Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps Maxing active to detect unlocks"
                setShowBadge(false)
            }
            
            val remindersChannel = NotificationChannel(
                CHANNEL_ID_REMINDERS,
                "Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Put phone back reminders"
            }

            notificationManager.createNotificationChannel(persistentChannel)
            notificationManager.createNotificationChannel(remindersChannel)
        }
    }

    fun buildPersistentNotification(isPaused: Boolean): Notification {
        val openIntent = Intent(context, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val pauseIntent = Intent(context, MaxingForegroundService::class.java).apply {
            action = ACTION_PAUSE
        }
        val pausePendingIntent = PendingIntent.getService(
            context, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_PERSISTENT)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Maxing is Active")
            .setContentText(if (isPaused) "Reminders paused for this session" else "Monitoring for unlocks")
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        if (!isPaused) {
            builder.addAction(android.R.drawable.ic_media_pause, "Pause", pausePendingIntent)
        } else {
            val resumeIntent = Intent(context, MaxingForegroundService::class.java).apply {
                action = ACTION_RESUME
            }
            val resumePendingIntent = PendingIntent.getService(
                context, 2, resumeIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(android.R.drawable.ic_media_play, "Resume", resumePendingIntent)
        }

        return builder.build()
    }

    fun processReminderNotification(sessionStartTime: Long) {
        val openIntent = Intent(context, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            context, 3, openIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val mins = (System.currentTimeMillis() - sessionStartTime) / 60000L
        val minString = if (mins == 1L) "min" else "mins"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Maxing Reminder")
            .setContentText("$mins $minString Put the phone back")
            .setContentIntent(openPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        notificationManager.notify(REMINDER_NOTIFICATION_ID, notification)
    }

    fun dismissReminder() {
        notificationManager.cancel(REMINDER_NOTIFICATION_ID)
    }
}
