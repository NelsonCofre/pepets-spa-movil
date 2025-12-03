package com.example.pepet_spa.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val CLIENTE_BASE_URL = "http://10.0.2.2:8081/"
    private const val MASCOTA_BASE_URL = "http://10.0.2.2:8083/"
    private const val CITA_BASE_URL = "http://10.0.2.2:8085/"

    val clienteApi: ClienteAPI by lazy {
        Retrofit.Builder()
            .baseUrl(CLIENTE_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClienteAPI::class.java)
    }

    val mascotaApi: MascotaAPI by lazy {
        Retrofit.Builder()
            .baseUrl(MASCOTA_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MascotaAPI::class.java)
    }

    val citaApi: CitaAPI by lazy {
        Retrofit.Builder()
            .baseUrl(CITA_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CitaAPI::class.java)
    }
}
