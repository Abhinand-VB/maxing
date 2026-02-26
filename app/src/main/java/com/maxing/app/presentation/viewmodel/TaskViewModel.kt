package com.maxing.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxing.app.domain.entity.Task
import com.maxing.app.system.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel() {
    private val useCases = ServiceLocator.taskUseCases
    
    val tasks: StateFlow<List<Task>> = useCases.getTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addTask(title: String) {
        viewModelScope.launch {
            useCases.addTask(title)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            useCases.updateTask(task)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            useCases.deleteTask(taskId)
        }
    }

    fun toggleTaskDone(task: Task) {
        viewModelScope.launch {
            useCases.toggleTaskDone(task)
        }
    }
}
