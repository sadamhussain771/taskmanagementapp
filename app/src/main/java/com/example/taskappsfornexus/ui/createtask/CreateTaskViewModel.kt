package com.example.taskappsfornexus.ui.createtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskappsfornexus.data.model.CreateTaskRequest
import com.example.taskappsfornexus.data.model.Task
import com.example.taskappsfornexus.data.repository.TaskRepository
import com.example.taskappsfornexus.utils.LocationHelper
import com.example.taskappsfornexus.utils.LocationInfo
import com.example.taskappsfornexus.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTaskViewModel @Inject constructor(
    private val repository: TaskRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {
    
    private val _createTaskResult = MutableStateFlow<Resource<Task>?>(null)
    val createTaskResult: StateFlow<Resource<Task>?> = _createTaskResult.asStateFlow()
    
    private val _currentLocation = MutableStateFlow<LocationInfo?>(null)
    val currentLocation: StateFlow<LocationInfo?> = _currentLocation.asStateFlow()
    
    fun createTask(title: String, description: String, imageUrl: String? = null) {
        if (title.isBlank() || description.isBlank()) {
            _createTaskResult.value = Resource.Error("Title and description are required")
            return
        }
        
        _createTaskResult.value = Resource.Loading()
        viewModelScope.launch {
            val location = _currentLocation.value
            val request = CreateTaskRequest(
                title = title,
                body = description,
                imageUrl = imageUrl,
                latitude = location?.latitude,
                longitude = location?.longitude
            )
            _createTaskResult.value = repository.createTask(request)
        }
    }
    
    fun getCurrentLocation() {
        viewModelScope.launch {
            val locationInfo = locationHelper.getCurrentLocationWithName()
            _currentLocation.value = locationInfo
        }
    }
    
    fun clearCreateTaskResult() {
        _createTaskResult.value = null
    }
}