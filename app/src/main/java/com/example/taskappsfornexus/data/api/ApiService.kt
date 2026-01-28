package com.example.taskappsfornexus.data.api

import com.example.taskappsfornexus.data.model.CreateTaskRequest
import com.example.taskappsfornexus.data.model.Task
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    
    @GET("posts")
    suspend fun getTasks(): Response<List<Task>>
    
    @POST("posts")
    suspend fun createTask(@Body task: CreateTaskRequest): Response<Task>
}