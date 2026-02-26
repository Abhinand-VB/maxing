package com.maxing.app.domain.usecase

import com.maxing.app.domain.entity.Task
import com.maxing.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeTaskRepository : TaskRepository {
    private val tasks = mutableListOf<Task>()
    private val flow = MutableStateFlow<List<Task>>(emptyList())

    override fun getTasks(): Flow<List<Task>> = flow.asStateFlow()

    override suspend fun addTask(task: Task) {
        tasks.add(task)
        flow.value = tasks.toList()
    }

    override suspend fun updateTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task
            flow.value = tasks.toList()
        }
    }

    override suspend fun deleteTask(taskId: String) {
        tasks.removeAll { it.id == taskId }
        flow.value = tasks.toList()
    }
}

class TaskUseCasesTest {
    private lateinit var repository: FakeTaskRepository
    private lateinit var useCases: TaskUseCases

    @Before
    fun setup() {
        repository = FakeTaskRepository()
        useCases = TaskUseCases(
            getTasks = GetTasks(repository),
            addTask = AddTask(repository),
            updateTask = UpdateTask(repository),
            deleteTask = DeleteTask(repository),
            toggleTaskDone = ToggleTaskDone(repository)
        )
    }

    @Test
    fun `addTask adds a new task with false isDone flag`() = runTest {
        useCases.addTask("Buy milk")
        val tasks = repository.getTasks().value
        assertEquals(1, tasks.size)
        assertEquals("Buy milk", tasks[0].title)
        assertFalse(tasks[0].isDone)
    }

    @Test
    fun `toggleTaskDone switches the isDone flag`() = runTest {
        useCases.addTask("Test Task")
        val task = repository.getTasks().value[0]
        
        useCases.toggleTaskDone(task)
        
        val updatedTask = repository.getTasks().value[0]
        assertTrue(updatedTask.isDone)
    }
}
