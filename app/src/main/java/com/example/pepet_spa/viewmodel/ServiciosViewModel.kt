package com.example.pepet_spa.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pepet_spa.api.RetrofitInstance
import com.example.pepet_spa.model.Servicio

class ServiciosViewModel : ViewModel() {

    suspend fun getServicios(): List<Servicio> {
        return try {
            RetrofitInstance.citaApi.getServicios()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
