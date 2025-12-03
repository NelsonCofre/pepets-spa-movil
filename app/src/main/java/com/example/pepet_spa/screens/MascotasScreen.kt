package com.example.pepet_spa.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pepet_spa.model.Mascota
import com.example.pepet_spa.utils.SessionManager
import com.example.pepet_spa.viewmodel.MascotasViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotasScreen(
    navController: NavHostController,
    viewModel: MascotasViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val session = remember { SessionManager(ctx) }
    val clienteId = session.getClienteId()

    val scope = rememberCoroutineScope()

    var mascotas by remember { mutableStateOf(listOf<Mascota>()) }
    var loading by remember { mutableStateOf(false) }

    // CAMPOS PARA CREAR/EDITAR
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }

    var editando by remember { mutableStateOf<Mascota?>(null) } // si no es null, estamos editando

    LaunchedEffect(clienteId) {
        loading = true
        mascotas = viewModel.getMascotas(clienteId)
        loading = false
    }

    fun limpiarFormulario() {
        nombre = ""
        tipo = ""
        edad = ""
        editando = null
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // -------------------------
        // 🐶 FORMULARIO
        // -------------------------
        Text(
            if (editando == null) "Crear Mascota" else "Editar Mascota",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = tipo,
            onValueChange = { tipo = it },
            label = { Text("Tipo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = edad,
            onValueChange = { edad = it },
            label = { Text("Edad (número)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ------ BOTÓN CREAR O EDITAR ------
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {

                    if (nombre.isBlank() || tipo.isBlank() || edad.toIntOrNull() == null) return@launch

                    if (editando == null) {
                        // CREAR
                        val nueva = Mascota(
                            id = null,
                            clienteId = clienteId,
                            nombre = nombre,
                            tipo = tipo,
                            edad = edad.toInt()
                        )
                        viewModel.crearMascota(nueva)

                    } else {
                        // EDITAR
                        val actualizada = Mascota(
                            id = editando!!.id,
                            clienteId = clienteId,
                            nombre = nombre,
                            tipo = tipo,
                            edad = edad.toInt()
                        )
                        viewModel.actualizarMascota(editando!!.id!!, actualizada)
                    }

                    // Recargar lista
                    mascotas = viewModel.getMascotas(clienteId)
                    limpiarFormulario()
                }
            }
        ) {
            Text(if (editando == null) "Crear Mascota" else "Guardar Cambios")
        }

        if (editando != null) {
            TextButton(onClick = { limpiarFormulario() }) {
                Text("Cancelar edición")
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // -------------------------
        // 🐾 LISTA DE MASCOTAS
        // -------------------------
        Text("Mis Mascotas", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(10.dp))

        if (loading) {
            CircularProgressIndicator()
        } else if (mascotas.isEmpty()) {
            Text("Aún no tienes mascotas registradas.")
        } else {

            LazyColumn {
                items(mascotas) { mascota ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(mascota.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("Tipo: ${mascota.tipo}")
                            Text("Edad: ${mascota.edad}")

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // EDITAR
                                Button(
                                    onClick = {
                                        editando = mascota
                                        nombre = mascota.nombre
                                        tipo = mascota.tipo
                                        edad = mascota.edad.toString()
                                    }
                                ) {
                                    Text("Editar")
                                }

                                // ELIMINAR
                                Button(
                                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error),
                                    onClick = {
                                        scope.launch {
                                            viewModel.eliminarMascota(mascota.id!!)
                                            mascotas = viewModel.getMascotas(clienteId)
                                        }
                                    }
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
