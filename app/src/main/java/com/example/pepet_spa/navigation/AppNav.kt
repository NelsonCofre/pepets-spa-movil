package com.example.pepet_spa.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

import com.example.pepet_spa.screens.*

@Composable
fun AppNav() {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomRoutes = listOf(
        Screen.Servicios.route,
        Screen.Mascotas.route,
        Screen.Citas.route,
        Screen.Perfil.route
    )

    val showBottomBar = currentRoute in bottomRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp) // espacio alrededor (flotante)
                ) {
                    NavigationBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clip(RoundedCornerShape(28.dp)),
                        tonalElevation = 10.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        BottomItem.values().forEach { item ->
                            val selected = currentRoute == item.route

                            val scale by animateFloatAsState(
                                targetValue = if (selected) 1.25f else 1f,
                                label = "scale"
                            )

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id)
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        item.icon,
                                        contentDescription = item.label,
                                        modifier = Modifier.size((24 * scale).dp)
                                    )
                                },
                                label = {
                                    if (selected) Text(item.label)
                                },
                                alwaysShowLabel = false,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(
                "crearCita/{servicioId}/{mascotaId}",
                arguments = listOf(
                    navArgument("servicioId") { type = NavType.LongType },
                    navArgument("mascotaId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                CrearCitaScreen(
                    nav = navController,
                    servicioIdArg = backStackEntry.arguments!!.getLong("servicioId"),
                    mascotaIdArg = backStackEntry.arguments!!.getLong("mascotaId")
                )
            }

            composable(Screen.Login.route) { LoginScreen(navController) }
            composable(Screen.Register.route) { RegisterScreen(navController) }
            composable(Screen.Servicios.route) { ServiciosScreen(navController) }
            composable(Screen.Mascotas.route) { MascotasScreen(navController) }
            composable(Screen.Citas.route) { CitasScreen(navController) }
            composable(Screen.Perfil.route) { PerfilScreen(navController) }
        }
    }
}

