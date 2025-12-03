package com.example.pepet_spa.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")

    object Home : Screen("home")
    object Servicios : Screen("servicios")
    object Mascotas : Screen("mascotas")
    object Citas : Screen("citas")
    object Perfil : Screen("perfil")

    object CrearMascota : Screen("crearMascota")
    object CrearCita : Screen("crearCita/{servicioId}/{mascotaId}")
}
