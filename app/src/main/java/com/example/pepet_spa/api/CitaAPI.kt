package com.example.pepet_spa.api
import com.example.pepet_spa.model.Cita
import com.example.pepet_spa.model.Servicio
import retrofit2.http.*

interface CitaAPI {

    @GET("api/servicios")
    suspend fun getServicios(): List<Servicio>

    @POST("api/citas")
    suspend fun crearCita(@Body cita: Cita): Cita

    @GET("api/citas/cliente/{clienteId}")
    suspend fun getCitas(@Path("clienteId") clienteId: Long): List<Cita>

    @GET("api/servicios/{id}")
    suspend fun getServicioById(@Path("id") id: Long): Servicio

    @DELETE("api/citas/{id}")
    suspend fun eliminarCita(@Path("id") id: Long)

}
