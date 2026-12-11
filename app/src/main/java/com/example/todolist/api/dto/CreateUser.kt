package com.example.todolist.api.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class CreateUser(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("photoUrl") val photoUrl: String
)