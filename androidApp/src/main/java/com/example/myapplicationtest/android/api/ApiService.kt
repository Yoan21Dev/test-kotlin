package com.example.myapplicationtest.android.api

import okhttp3.ResponseBody
import retrofit2.http.GET

interface ApiService {
    // Endpoint para Arcadia Viajes - devuelve texto plano
    @GET("/")
    suspend fun getArcadiaGreeting(): ResponseBody
}

