package com.example.reserved.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // ⚠️ IMPORTANTE:
    // Copia tu URL exacta del navegador y pégala aquí.
    // Asegúrate de que termine en /api/
    private const val BASE_URL = "https://reserved-backend.onrender.com/api/"

    // --- CONFIGURACIÓN ANTI-DORMIR (TIMEOUT) ---
    // Esto hace que la app espere hasta 60 segundos si Render está durmiendo(se cambio a 200 pq el render acepta minimo 120)
    private val client = OkHttpClient.Builder()
        .connectTimeout(200, TimeUnit.SECONDS)
        .readTimeout(200, TimeUnit.SECONDS)
        .writeTimeout(200, TimeUnit.SECONDS)
        .build()

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client) // Le inyectamos la paciencia extra
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}