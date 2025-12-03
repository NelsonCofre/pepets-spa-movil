package com.example.pepet_spa.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pepet_spa.api.RetrofitInstance
import com.example.pepet_spa.model.Cliente
import com.example.pepet_spa.model.LoginRequest
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    var registeredUser = mutableStateOf<Cliente?>(null)
        private set

    var loggedUser = mutableStateOf<Cliente?>(null)
        private set

    fun login(email: String, pass: String, onResult: (Cliente?) -> Unit = {}) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val request = LoginRequest(email, pass)
                val user: Cliente? = RetrofitInstance.clienteApi.login(request)
                loggedUser.value = user
                onResult(user)
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Error al iniciar sesión"
                onResult(null)
            } finally {
                isLoading.value = false
            }
        }
    }


    fun register(nombre: String, email: String, password: String, onResult: (Cliente?) -> Unit = {}) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val cliente = Cliente(
                    id = null, // nullable, viene null al crear
                    nombre = nombre,
                    email = email,
                    password = password
                )
                val created: Cliente? = RetrofitInstance.clienteApi.register(cliente)
                registeredUser.value = created
                onResult(created)
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Error al registrar"
                onResult(null)
            } finally {
                isLoading.value = false
            }
        }
    }

    // Helper para obtener ID y email seguros
    fun getLoggedUserId(): Long = loggedUser.value?.id ?: 0L
    fun getLoggedUserEmail(): String = loggedUser.value?.email ?: ""
}
