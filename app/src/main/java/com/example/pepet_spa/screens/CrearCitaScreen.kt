package com.example.pepet_spa.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pepet_spa.model.Cita
import com.example.pepet_spa.model.Mascota
import com.example.pepet_spa.utils.SessionManager
import com.example.pepet_spa.viewmodel.CitasViewModel
import com.example.pepet_spa.viewmodel.MascotasViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearCitaScreen(
    nav: NavHostController,
    servicioIdArg: Long,
    mascotaIdArg: Long,
    citasViewModel: CitasViewModel = viewModel(),
    mascotasViewModel: MascotasViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val session = remember { SessionManager(ctx) }

    val clienteId = session.getClienteId()

    var servicioId by remember { mutableStateOf(servicioIdArg) }
    var mascotaId by remember { mutableStateOf(mascotaIdArg) }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var mascotas by remember { mutableStateOf(listOf<Mascota>()) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(clienteId) {
        if (clienteId > 0) {
            mascotas = mascotasViewModel.getMascotas(clienteId)

            if (mascotaId == 0L && mascotas.isNotEmpty()) {
                mascotaId = mascotas.first().id ?: 0L
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            "Agendar Cita",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                // ----------------- MASCOTAS -----------------
                if (mascotas.isNotEmpty()) {
                    var expanded by remember { mutableStateOf(false) }
                    var selectedIndex by remember {
                        mutableStateOf(mascotas.indexOfFirst { it.id == mascotaId }.coerceAtLeast(0))
                    }

                    Text("Mascota", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = mascotas[selectedIndex].nombre,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            mascotas.forEachIndexed { index, mascota ->
                                DropdownMenuItem(
                                    text = { Text(mascota.nombre) },
                                    onClick = {
                                        selectedIndex = index
                                        mascotaId = mascota.id ?: 0L
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                }

                // ----------------- FECHA -----------------
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (AAAA-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ----------------- HORA -----------------
                OutlinedTextField(
                    value = hora,
                    onValueChange = { hora = it },
                    label = { Text("Hora (HH:MM)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = {
                scope.launch {
                    if (clienteId > 0L) {
                        val cita = Cita(
                            id = null,
                            clienteId = clienteId,
                            mascotaId = mascotaId,
                            servicioId = servicioId,
                            fecha = fecha,
                            hora = hora,
                            estado = "pendiente"
                        )
                        citasViewModel.crearCita(cita)
                        nav.popBackStack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Confirmar Cita")
        }
    }
}
