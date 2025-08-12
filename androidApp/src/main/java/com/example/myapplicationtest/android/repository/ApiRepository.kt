package com.example.myapplicationtest.android.repository

import com.example.myapplicationtest.android.api.RetrofitClient
import com.example.myapplicationtest.android.data.SimpleResponse

class ApiRepository {
    private val apiService = RetrofitClient.apiService

    // Método para obtener el saludo de Arcadia Viajes
    suspend fun getArcadiaGreeting(): Result<SimpleResponse> {
        return try {
            android.util.Log.d("ApiRepository", "Intentando conectar a Arcadia Viajes...")
            val responseBody = apiService.getArcadiaGreeting()
            val message = responseBody.string()
            android.util.Log.d("ApiRepository", "Respuesta exitosa de Arcadia: $message")
            Result.success(SimpleResponse(message))
        } catch (e: Exception) {
            android.util.Log.e("ApiRepository", "Error getting Arcadia greeting: ${e.message}", e)
            Result.failure(e)
        }
    }
}

