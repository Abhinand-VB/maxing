package com.maxing.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.maxing.app.domain.entity.Task
import com.maxing.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

val Context.taskDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasks")

class TaskRepositoryImpl(private val context: Context) : TaskRepository {

    companion object {
        val KEY_TASKS_JSON = stringPreferencesKey("tasks_json")
    }

    private fun parseTasks(jsonString: String?): List<Task> {
        if (jsonString.isNullOrBlank()) return emptyList()
        val list = mutableListOf<Task>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Task(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        isDone = obj.getBoolean("isDone"),
                        createdAt = obj.getLong("createdAt")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun serializeTasks(tasks: List<Task>): String {
        val array = JSONArray()
        for (task in tasks) {
            val obj = JSONObject()
            obj.put("id", task.id)
            obj.put("title", task.title)
            obj.put("isDone", task.isDone)
            obj.put("createdAt", task.createdAt)
            array.put(obj)
        }
        return array.toString()
    }

    override fun getTasks(): Flow<List<Task>> {
        return context.taskDataStore.data.map { preferences ->
            parseTasks(preferences[KEY_TASKS_JSON]).sortedWith(
                compareBy<Task> { it.isDone }.thenByDescending { it.createdAt }
            )
        }
    }

    override suspend fun addTask(task: Task) {
        context.taskDataStore.edit { preferences ->
            val list = parseTasks(preferences[KEY_TASKS_JSON]).toMutableList()
            list.add(0, task) // Add at start for descending order visually, though sorted later
            preferences[KEY_TASKS_JSON] = serializeTasks(list)
        }
    }

    override suspend fun updateTask(task: Task) {
        context.taskDataStore.edit { preferences ->
            val list = parseTasks(preferences[KEY_TASKS_JSON]).toMutableList()
            val index = list.indexOfFirst { it.id == task.id }
            if (index != -1) {
                list[index] = task
                preferences[KEY_TASKS_JSON] = serializeTasks(list)
            }
        }
    }

    override suspend fun deleteTask(taskId: String) {
        context.taskDataStore.edit { preferences ->
            val list = parseTasks(preferences[KEY_TASKS_JSON]).toMutableList()
            if (list.removeAll { it.id == taskId }) {
                preferences[KEY_TASKS_JSON] = serializeTasks(list)
            }
        }
    }
}
