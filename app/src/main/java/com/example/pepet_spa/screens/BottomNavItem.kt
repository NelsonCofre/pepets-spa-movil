package com.example.pepet_spa.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomItem(
    val label: String,
    val route: String,
    val icon: ImageVector
) {
    Servicios("Servicios", Screen.Servicios.route, Icons.Default.Home),
    Mascotas("Mascotas", Screen.Mascotas.route, Icons.Default.Pets),
    Citas("Citas", Screen.Citas.route, Icons.Default.Event),
    Perfil("Perfil", Screen.Perfil.route, Icons.Default.AccountCircle)
}
