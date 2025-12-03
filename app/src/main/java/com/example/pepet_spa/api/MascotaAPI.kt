package com.example.pepet_spa.api

import com.example.pepet_spa.model.Mascota
import retrofit2.http.*

interface MascotaAPI {

    @GET("api/mascotas/cliente/{clienteId}")
    suspend fun getMascotas(@Path("clienteId") clienteId: Long): List<Mascota>

    @POST("api/mascotas/crear")
    suspend fun crearMascota(@Body mascota: Mascota): Mascota

    @PUT("api/mascotas/{id}")
    suspend fun actualizarMascota(
        @Path("id") id: Long,
        @Body mascota: Mascota
    ): Mascota

    @DELETE("api/mascotas/{id}")
    suspend fun eliminarMascota(@Path("id") id: Long)


    @GET("api/mascotas/{id}")
    suspend fun getMascotaById(@Path("id") id: Long): Mascota

}
