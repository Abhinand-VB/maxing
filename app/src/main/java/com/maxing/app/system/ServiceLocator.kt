package com.maxing.app.system

import android.content.Context
import com.maxing.app.data.SessionRepositoryImpl
import com.maxing.app.data.SettingsRepositoryImpl
import com.maxing.app.data.TaskRepositoryImpl
import com.maxing.app.domain.repository.SessionRepository
import com.maxing.app.domain.repository.SettingsRepository
import com.maxing.app.domain.repository.TaskRepository
import com.maxing.app.domain.usecase.AddTask
import com.maxing.app.domain.usecase.DeleteTask
import com.maxing.app.domain.usecase.EndUnlockSession
import com.maxing.app.domain.usecase.GetSettings
import com.maxing.app.domain.usecase.GetTasks
import com.maxing.app.domain.usecase.PauseRemindersForSession
import com.maxing.app.domain.usecase.ResumeRemindersForSession
import com.maxing.app.domain.usecase.SessionUseCases
import com.maxing.app.domain.usecase.SettingsUseCases
import com.maxing.app.domain.usecase.StartUnlockSession
import com.maxing.app.domain.usecase.TaskUseCases
import com.maxing.app.domain.usecase.ToggleTaskDone
import com.maxing.app.domain.usecase.UpdateSettings
import com.maxing.app.domain.usecase.UpdateTask

object ServiceLocator {

    @Volatile
    private var isInitialized = false

    lateinit var taskRepository: TaskRepository
    lateinit var settingsRepository: SettingsRepository
    lateinit var sessionRepository: SessionRepository

    lateinit var taskUseCases: TaskUseCases
    lateinit var settingsUseCases: SettingsUseCases
    lateinit var sessionUseCases: SessionUseCases

    fun init(context: Context) {
        if (isInitialized) return
        val applicationContext = context.applicationContext
        
        taskRepository = TaskRepositoryImpl(applicationContext)
        settingsRepository = SettingsRepositoryImpl(applicationContext)
        sessionRepository = SessionRepositoryImpl()

        taskUseCases = TaskUseCases(
            getTasks = GetTasks(taskRepository),
            addTask = AddTask(taskRepository),
            updateTask = UpdateTask(taskRepository),
            deleteTask = DeleteTask(taskRepository),
            toggleTaskDone = ToggleTaskDone(taskRepository)
        )

        settingsUseCases = SettingsUseCases(
            getSettings = GetSettings(settingsRepository),
            updateSettings = UpdateSettings(settingsRepository)
        )

        sessionUseCases = SessionUseCases(
            startUnlockSession = StartUnlockSession(sessionRepository),
            endUnlockSession = EndUnlockSession(sessionRepository),
            pauseRemindersForSession = PauseRemindersForSession(sessionRepository),
            resumeRemindersForSession = ResumeRemindersForSession(sessionRepository)
        )
        isInitialized = true
    }
}
