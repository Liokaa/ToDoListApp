package com.example.todolist.api.dto

data class UpdateUser(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val photoUrl: String? = null
)