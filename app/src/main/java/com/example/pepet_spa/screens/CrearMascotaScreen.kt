package com.example.pepet_spa.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pepet_spa.model.Mascota
import com.example.pepet_spa.utils.SessionManager
import com.example.pepet_spa.viewmodel.MascotasViewModel
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
fun CrearMascotaScreen(
    nav: NavHostController,
    viewModel: MascotasViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val session = remember { SessionManager(ctx) }
    val clienteId = session.getClienteId()

    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var edadText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Crear Mascota", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = tipo,
            onValueChange = { tipo = it },
            label = { Text("Tipo") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = edadText,
            onValueChange = { edadText = it },
            label = { Text("Edad") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val edad = edadText.toIntOrNull() ?: 0
                if (clienteId <= 0L) return@Button
                val mascota = Mascota(id = null, clienteId = clienteId, nombre = nombre, tipo = tipo, edad = edad)

                scope.launch {
                    loading = true
                    val created = viewModel.crearMascota(mascota)
                    loading = false

                    if (created != null) {
                        nav.navigate("mascotas") {
                            popUpTo("mascotas") { inclusive = true }
                        }
                    } else {
                        // opcional: mostrar error
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
            else Text("Crear")
        }
    }
}
