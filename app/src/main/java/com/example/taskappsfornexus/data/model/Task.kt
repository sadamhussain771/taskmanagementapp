package com.example.taskappsfornexus.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Task(
    @SerializedName("id")
    val id: Int = 0,
    @SerializedName("title")
    val title: String,
    @SerializedName("body")
    val description: String,
    @SerializedName("userId")
    val userId: Int = 1,
    val imageUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) : Parcelable