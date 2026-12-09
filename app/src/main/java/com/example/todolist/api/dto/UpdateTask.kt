package com.example.todolist.api.dto

data class UpdateTask(
    val title: String? = null,
    val description: String? = null,
    val completed: Boolean? = null,
    val groupId: String? = null,
    val assigneeIds: List<String>? = null
)