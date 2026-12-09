package com.example.todolist.api.dto

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // La BASE_URL debe apuntar al dominio raíz de la API y terminar con '/'
    // Esta muy raro esto porque complica mucho usar git y trabajar en otras PCs
    private const val BASE_URL = "http://192.168.3.209:3000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}