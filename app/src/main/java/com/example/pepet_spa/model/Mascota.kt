package com.example.pepet_spa.model

data class Mascota(
    val id: Long? = null,
    val clienteId: Long,
    val nombre: String,
    val tipo: String,
    val edad: Int
)
