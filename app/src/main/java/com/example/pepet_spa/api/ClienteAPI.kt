package com.example.pepet_spa.api
import com.example.pepet_spa.model.Cliente
import com.example.pepet_spa.model.LoginRequest
import retrofit2.http.*

interface ClienteAPI {
    @POST("api/clientes/login")
    suspend fun login(@Body request: LoginRequest): Cliente

    @POST("api/clientes/register")
    suspend fun register(@Body cliente: Cliente): Cliente
}

