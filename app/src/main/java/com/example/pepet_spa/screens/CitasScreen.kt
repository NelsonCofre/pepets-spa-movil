package com.example.pepet_spa.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pepet_spa.model.Cita
import com.example.pepet_spa.viewmodel.CitasViewModel
import com.example.pepet_spa.viewmodel.MascotasViewModel
import com.example.pepet_spa.utils.SessionManager
import kotlinx.coroutines.launch

@Composable
fun CitasScreen(
    nav: NavHostController,
    citasViewModel: CitasViewModel = viewModel(),
    mascotasViewModel: MascotasViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val session = remember { SessionManager(ctx) }
    val clienteId = session.getClienteId()

    var citas by remember { mutableStateOf(listOf<Cita>()) }
    var loading by remember { mutableStateOf(false) }

    val mascotaNombres = remember { mutableStateMapOf<Long, String>() }
    val servicioNombres = remember { mutableStateMapOf<Long, String>() }

    val scope = rememberCoroutineScope()

    LaunchedEffect(clienteId) {
        if (clienteId > 0) {
            loading = true
            citas = citasViewModel.getCitas(clienteId)
            loading = false

            citas.forEach { cita ->

                if (!mascotaNombres.containsKey(cita.mascotaId)) {
                    scope.launch {
                        val mascota = mascotasViewModel.getMascotaById(cita.mascotaId)
                        mascotaNombres[cita.mascotaId] =
                            mascota?.nombre ?: "Mascota desconocida"
                    }
                }

                if (!servicioNombres.containsKey(cita.servicioId)) {
                    scope.launch {
                        val servicio = citasViewModel.getServicioById(cita.servicioId)
                        servicioNombres[cita.servicioId] =
                            servicio?.nombre ?: "Servicio desconocido"
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            "Mis Citas",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (loading) {
            CircularProgressIndicator()
            return@Column
        }

        if (citas.isEmpty()) {
            Text("No tienes citas agendadas.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(citas) { cita ->

                    val mascotaNombre = mascotaNombres[cita.mascotaId] ?: "Cargando..."
                    val servicioNombre = servicioNombres[cita.servicioId] ?: "Cargando..."

                    Card(
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {

                            Text(
                                "Servicio: $servicioNombre",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Mascota: $mascotaNombre")
                            Text("Fecha: ${cita.fecha} - ${cita.hora}")
                            Text(
                                "Estado: ${cita.estado}",
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {

                                Button(
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
                                    onClick = {
                                        scope.launch {
                                            cita.id?.let {
                                                citasViewModel.eliminarCita(it)
                                                citas = citasViewModel.getCitas(clienteId)
                                            }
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
