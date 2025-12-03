package com.example.pepet_spa.viewmodel
import androidx.lifecycle.ViewModel
import com.example.pepet_spa.api.RetrofitInstance
import com.example.pepet_spa.model.Mascota

class MascotasViewModel : ViewModel() {

    suspend fun getMascotas(clienteId: Long): List<Mascota> {
        return try {
            RetrofitInstance.mascotaApi.getMascotas(clienteId)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun crearMascota(mascota: Mascota): Mascota? {
        return try {
            RetrofitInstance.mascotaApi.crearMascota(mascota)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun actualizarMascota(id: Long, mascota: Mascota): Mascota? {
        return try {
            RetrofitInstance.mascotaApi.actualizarMascota(id, mascota)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun eliminarMascota(id: Long): Boolean {
        return try {
            RetrofitInstance.mascotaApi.eliminarMascota(id)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getMascotaById(id: Long): Mascota? {
        return try {
            RetrofitInstance.mascotaApi.getMascotaById(id)
        } catch (e: Exception) {
            null
        }
    }
}
