package com.example.taskappsfornexus.data.model

data class CreateTaskRequest(
    val title: String,
    val body: String,
    val userId: Int = 1,
    val imageUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
