package com.example.pepet_spa.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    // Guardar sesión incluyendo nombre
    fun saveSession(id: Long, email: String, nombre: String) {
        prefs.edit()
            .putLong("clienteId", id)
            .putString("email", email)
            .putString("nombre", nombre)
            .apply()
    }

    fun getClienteId(): Long = prefs.getLong("clienteId", -1L)
    fun getClienteEmail(): String? = prefs.getString("email", null)
    fun getClienteNombre(): String? = prefs.getString("nombre", null)

    fun logout() {
        prefs.edit().clear().apply()
    }
}
