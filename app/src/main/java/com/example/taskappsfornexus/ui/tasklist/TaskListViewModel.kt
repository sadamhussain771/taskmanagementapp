package com.example.taskappsfornexus.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskappsfornexus.data.model.Task
import com.example.taskappsfornexus.data.repository.TaskRepository
import com.example.taskappsfornexus.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {
    
    private val _tasks = MutableStateFlow<Resource<List<Task>>>(Resource.Loading())
    val tasks: StateFlow<Resource<List<Task>>> = _tasks.asStateFlow()
    
    init {
        loadTasks()
        viewModelScope.launch {
            repository.tasksFlow.collect { resource ->
                _tasks.value = resource
            }
        }
    }
    
    fun loadTasks() {
        viewModelScope.launch {
            val result = repository.getTasks()
            _tasks.value = result
        }
    }
    
    fun refreshTasks() {
        loadTasks()
    }
}