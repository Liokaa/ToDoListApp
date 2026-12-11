package com.example.todolist.api.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class TaskDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("completed") val completed: Boolean = false,
    @SerializedName("groupId") val groupId: String? = null,
    @SerializedName("assigneeIds") val assigneeIds: List<String>? = null,
    @SerializedName("userId") val userId: String? = null
)