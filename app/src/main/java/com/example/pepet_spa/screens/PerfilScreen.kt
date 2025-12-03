package com.example.pepet_spa.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pepet_spa.navigation.Screen
import com.example.pepet_spa.utils.SessionManager

@Composable
fun PerfilScreen(navController: NavController) {

    val ctx = LocalContext.current
    val session = remember { SessionManager(ctx) }

    val nombre = session.getClienteNombre() ?: "No definido"
    val email = session.getClienteEmail() ?: "No definido"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Mi Perfil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        // Tarjeta con los datos del usuario
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text("Nombre:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(nombre, fontSize = 18.sp)

                Spacer(Modifier.height(12.dp))

                Text("Correo:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(email, fontSize = 18.sp)
            }
        }

        Spacer(Modifier.height(40.dp))

        // Botón cerrar sesión
        Button(
            onClick = {
                session.logout()   // ← aquí está el fix
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar Sesión", color = MaterialTheme.colorScheme.onError)
        }
    }
}
