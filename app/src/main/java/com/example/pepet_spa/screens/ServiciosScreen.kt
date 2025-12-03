package com.example.pepet_spa.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.pepet_spa.viewmodel.ServiciosViewModel
import com.example.pepet_spa.model.Servicio

@Composable
fun ServiciosScreen(nav: NavHostController) {

    val vm: ServiciosViewModel = viewModel()
    var servicios by remember { mutableStateOf(listOf<Servicio>()) }

    LaunchedEffect(true) {
        servicios = vm.getServicios()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Servicios",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (servicios.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Cargando servicios...", color = Color.Gray)
            }
        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(servicios) { servicio ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // Imagen
                            if (!servicio.imagenUrl.isNullOrEmpty()) {
                                Image(
                                    painter = rememberAsyncImagePainter(servicio.imagenUrl),
                                    contentDescription = servicio.nombre,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(90.dp)
                                        .background(Color.LightGray, RoundedCornerShape(8.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .background(Color.Gray, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Sin imagen", color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(servicio.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(servicio.descripcion ?: "", color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Precio: \$${servicio.precio}", style = MaterialTheme.typography.bodyMedium)
                                Text("Duración: ${servicio.duracionMin} min", style = MaterialTheme.typography.bodyMedium)

                                Spacer(modifier = Modifier.height(12.dp))

                                // BOTÓN RESERVAR
                                Button(
                                    onClick = {
                                        nav.navigate("crearCita/${servicio.id}/0")
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Reservar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
