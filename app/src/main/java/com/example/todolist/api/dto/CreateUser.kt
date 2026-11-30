package com.example.todolist.api.dto

data class CreateUser (
    val name: String,
    val email: String,
    val password: String,
    val photoUrl: String,
)
