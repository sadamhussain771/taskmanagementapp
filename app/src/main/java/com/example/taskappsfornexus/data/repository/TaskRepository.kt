package com.example.taskappsfornexus.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.taskappsfornexus.data.api.ApiService
import com.example.taskappsfornexus.data.model.CreateTaskRequest
import com.example.taskappsfornexus.data.model.Task
import com.example.taskappsfornexus.utils.Resource
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class TaskRepository @Inject constructor(
    private val apiService: ApiService,
    @param:ApplicationContext private val context: Context
) {
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("tasks_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val _tasksFlow = MutableStateFlow<Resource<List<Task>>>(Resource.Loading())
    val tasksFlow: StateFlow<Resource<List<Task>>> = _tasksFlow.asStateFlow()
    
    private var nextLocalId = 10000
    private var apiTasks: List<Task> = emptyList()
    
    init {
        nextLocalId = sharedPreferences.getInt("next_local_id", 10000)
    }

//    get api and local tasks and combine...
    suspend fun getTasks(): Resource<List<Task>> {
        try {
            _tasksFlow.value = Resource.Loading()
            
            val localTasks = getLocalTasks()
            
            try {
                val response = apiService.getTasks()
                if (response.isSuccessful) {
                    apiTasks = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
            }
            val allTasks = localTasks + apiTasks
            
            val result = Resource.Success(allTasks)
            _tasksFlow.value = result
            return result
        } catch (e: Exception) {
            val localTasks = getLocalTasks()
            val result = Resource.Success(localTasks)
            _tasksFlow.value = result
            return result
        }
    }

//    create local task and save in prefs and combine..
    suspend fun createTask(task: CreateTaskRequest): Resource<Task> {
        return try {
            val newTask = Task(
                id = nextLocalId++,
                title = task.title,
                description = task.body,
                userId = task.userId,
                imageUrl = task.imageUrl,
                latitude = task.latitude,
                longitude = task.longitude
            )
            saveLocalTask(newTask)
            
            val localTasks = getLocalTasks()
            val allTasks = localTasks + apiTasks
            _tasksFlow.value = Resource.Success(allTasks)
            
            try {
                apiService.createTask(task)
            } catch (e: Exception) {
            }
            
            Resource.Success(newTask)
        } catch (e: Exception) {
            Resource.Error("Failed to create task: ${e.message}")
        }
    }
    
    private fun getLocalTasks(): List<Task> {
        val tasksJson = sharedPreferences.getString("local_tasks", "[]")
        val type = object : TypeToken<List<Task>>() {}.type
        return gson.fromJson(tasksJson, type) ?: emptyList()
    }
    
    private fun saveLocalTask(task: Task) {
        val currentTasks = getLocalTasks().toMutableList()
        currentTasks.add(0, task)
        
        val tasksJson = gson.toJson(currentTasks)
        sharedPreferences.edit {
            putString("local_tasks", tasksJson)
                .putInt("next_local_id", nextLocalId)
        }
    }
    
    fun refreshTasks() {
    }
}