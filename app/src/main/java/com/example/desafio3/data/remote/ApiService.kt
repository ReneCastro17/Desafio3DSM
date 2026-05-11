package com.example.desafio3.data.remote

import com.example.desafio3.models.JobOffer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Interfaz que define las rutas de la API
interface ApiService {
    @GET("academic/v1/jobs")
    suspend fun getJobOffers(): List<JobOffer>
}

// Cliente Singleton para inicializar Retrofit
object RetrofitClient {
    // La URL base siempre debe terminar en "/"
    private const val BASE_URL = "https://68163b7232debfe95dbdd500.mockapi.io/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Usa Gson para convertir el JSON al modelo
            .build()
            .create(ApiService::class.java)
    }
}