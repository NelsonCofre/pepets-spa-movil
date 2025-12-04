package com.example.pepet_spa.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pepet_spa.api.RetrofitInstance
import com.example.pepet_spa.model.Cita
import com.example.pepet_spa.model.Servicio

class CitasViewModel : ViewModel() {

    suspend fun crearCita(cita: Cita): Cita? {
        return try {
            RetrofitInstance.citaApi.crearCita(cita)
        } catch (e: Exception) {
            null
        }
    }


    suspend fun getCitas(clienteId: Long): List<Cita> {
        return try {
            RetrofitInstance.citaApi.getCitas(clienteId)
        } catch (e: Exception) {
            emptyList()
        }
    }


    suspend fun getServicioById(id: Long): Servicio? {
        return try {
            RetrofitInstance.citaApi.getServicioById(id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun eliminarCita(id: Long): Boolean {
        return try {
            RetrofitInstance.citaApi.eliminarCita(id)
            true
        } catch (e: Exception) {
            false
        }
    }







}
