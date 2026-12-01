package com.example.todolist.api.dto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // Obtener una lista de elementos
    @GET("users")
    suspend fun getUsers(): Response<List<User>>


    // Enviar datos (POST)
    @POST("users")
    suspend fun createUser(@Body user: CreateUser): Response<User>
}