package com.example.pepet_spa.model

data class Servicio(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val precio: Double?,
    val duracionMin: Int?,
    val imagenUrl: String?
)
