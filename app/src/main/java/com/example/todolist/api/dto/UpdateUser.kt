package com.example.todolist.api.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class UpdateUser(
    @SerializedName("name") val name: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("password") val password: String? = null,
    @SerializedName("photoUrl") val photoUrl: String? = null
)