package com.example.pepet_spa.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }

    var editando by remember { mutableStateOf<Mascota?>(null) }

    // MENSAJE DE ERROR
    var errorMsg by remember { mutableStateOf("") }

    // Dropdown
    var expanded by remember { mutableStateOf(false) }
    val tiposMascota = listOf("Perro", "Gato")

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
        errorMsg = ""
    }

    // FUNCION PARA VERIFICAR SI YA EXISTE
    fun existeMascota(nombre: String, tipo: String): Boolean {
        return mascotas.any {
            it.nombre.equals(nombre, ignoreCase = true) &&
                    it.tipo.equals(tipo, ignoreCase = true) &&
                    it.id != editando?.id
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        LazyColumn {

            // -------------------------
            // FORMULARIO
            // -------------------------
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = if (editando == null) "🐾 Registrar Mascota" else "✏️ Editar Mascota",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre de la mascota") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(Modifier.height(10.dp))

                        // -------- DROPDOWN TIPO --------
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            OutlinedTextField(
                                value = tipo,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tipo de mascota") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                singleLine = true
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                tiposMascota.forEach { seleccion ->
                                    DropdownMenuItem(
                                        text = { Text(seleccion) },
                                        onClick = {
                                            tipo = seleccion
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = edad,
                            onValueChange = { edad = it },
                            label = { Text("Edad") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            singleLine = true
                        )

                        // MENSAJE DE ERROR
                        if (errorMsg.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMsg,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),
                            shape = RoundedCornerShape(15.dp),
                            onClick = {
                                scope.launch {
                                    errorMsg = ""

                                    if (nombre.isBlank() || tipo.isBlank() || edad.toIntOrNull() == null) {
                                        errorMsg = "Completa correctamente todos los campos"
                                        return@launch
                                    }

                                    // 🚨 VERIFICACIÓN DE DUPLICADOS
                                    if (existeMascota(nombre, tipo)) {
                                        errorMsg = "Ya tienes una mascota registrada con ese nombre y tipo"
                                        return@launch
                                    }

                                    if (editando == null) {
                                        val nueva = Mascota(
                                            id = null,
                                            clienteId = clienteId,
                                            nombre = nombre,
                                            tipo = tipo,
                                            edad = edad.toInt()
                                        )
                                        viewModel.crearMascota(nueva)
                                    } else {
                                        val actualizada = Mascota(
                                            id = editando!!.id,
                                            clienteId = clienteId,
                                            nombre = nombre,
                                            tipo = tipo,
                                            edad = edad.toInt()
                                        )
                                        viewModel.actualizarMascota(
                                            editando!!.id!!,
                                            actualizada
                                        )
                                    }

                                    mascotas = viewModel.getMascotas(clienteId)
                                    limpiarFormulario()
                                }
                            }
                        ) {
                            Text(
                                text = if (editando == null) "Guardar Mascota" else "Guardar Cambios",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (editando != null) {
                            TextButton(onClick = { limpiarFormulario() }) {
                                Text("Cancelar edición")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    "🐶 Mis Mascotas",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            // -------------------------
            // LISTA DE MASCOTAS
            // -------------------------
            if (loading) {

                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

            } else if (mascotas.isEmpty()) {

                item {
                    Text("Aún no tienes mascotas registradas.")
                }

            } else {

                items(mascotas) { mascota ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(
                                mascota.nombre,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(4.dp))

                            Text("Tipo: ${mascota.tipo}")
                            Text("Edad: ${mascota.edad} años")

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                OutlinedButton(
                                    onClick = {
                                        editando = mascota
                                        nombre = mascota.nombre
                                        tipo = mascota.tipo
                                        edad = mascota.edad.toString()
                                        errorMsg = ""
                                    }
                                ) {
                                    Text("Editar")
                                }

                                Button(
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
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
