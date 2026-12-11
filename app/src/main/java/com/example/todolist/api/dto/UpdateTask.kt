package com.example.todolist.api.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class UpdateTask(
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("completed") val completed: Boolean? = null,
    @SerializedName("groupId") val groupId: String? = null,
    @SerializedName("assigneeIds") val assigneeIds: List<String>? = null
)