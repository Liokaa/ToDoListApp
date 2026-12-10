package com.example.todolist.api.dto

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Variable para pausar (false) o activar (true) la conexión con la API
    // Se mantiene todo el código de la app intacto sin realizar llamadas de red de fondo
    var isApiEnabled: Boolean = false

    // La BASE_URL debe apuntar al dominio raíz de la API y terminar con '/'
    private const val BASE_URL = "http://192.168.3.209:3000/"

    private val offlineInterceptor = Interceptor { chain ->
        if (!isApiEnabled) {
            // Si la API está pausada, intercepta la solicitud inmediatamente
            // y devuelve un status 503 sin realizar ninguna conexión a la red
            Response.Builder()
                .code(503)
                .message("API pausada temporalmente para pruebas locales")
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .body("{}".toResponseBody("application/json".toMediaType()))
                .build()
        } else {
            chain.proceed(chain.request())
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(offlineInterceptor)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}