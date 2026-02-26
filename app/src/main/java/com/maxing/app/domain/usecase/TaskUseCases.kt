package com.maxing.app.domain.usecase

import com.maxing.app.domain.entity.Task
import com.maxing.app.domain.repository.TaskRepository
import java.util.UUID

class GetTasks(private val repository: TaskRepository) {
    operator fun invoke() = repository.getTasks()
}

class AddTask(private val repository: TaskRepository) {
    suspend operator fun invoke(title: String) {
        if (title.isBlank()) return
        val task = Task(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            isDone = false,
            createdAt = System.currentTimeMillis()
        )
        repository.addTask(task)
    }
}

class UpdateTask(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) = repository.updateTask(task)
}

class DeleteTask(private val repository: TaskRepository) {
    suspend operator fun invoke(taskId: String) = repository.deleteTask(taskId)
}

class ToggleTaskDone(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) {
        repository.updateTask(task.copy(isDone = !task.isDone))
    }
}

data class TaskUseCases(
    val getTasks: GetTasks,
    val addTask: AddTask,
    val updateTask: UpdateTask,
    val deleteTask: DeleteTask,
    val toggleTaskDone: ToggleTaskDone
)
