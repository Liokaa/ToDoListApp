package com.example.todolist.api.dto

data class CreateTask(
    val title: String,
    val description: String? = null,
    val completed: Boolean = false,
    val groupId: String? = null,
    val assigneeIds: List<String>? = null,
    val userId: String? = null
)