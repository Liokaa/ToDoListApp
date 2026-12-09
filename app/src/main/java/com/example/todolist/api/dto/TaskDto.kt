package com.example.todolist.api.dto

data class TaskDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val completed: Boolean = false,
    val groupId: String? = null,
    val assigneeIds: List<String>? = null,
    val userId: String? = null
)