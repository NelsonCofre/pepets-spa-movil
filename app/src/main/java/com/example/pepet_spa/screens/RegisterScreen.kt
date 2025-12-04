package com.example.pepet_spa.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pepet_spa.navigation.Screen
import com.example.pepet_spa.utils.SessionManager
import com.example.pepet_spa.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(nav: NavHostController) {

    val vm: AuthViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val session = remember { SessionManager(ctx) }

    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    var showPass by remember { mutableStateOf(false) }
    var showConfirmPass by remember { mutableStateOf(false) }

    var registerError by remember { mutableStateOf<String?>(null) }

    val isLoading by vm.isLoading
    val errorMessage by vm.errorMessage

    // 🎨 Colores del sitio web
    val gradient = Brush.linearGradient(
        listOf(
            Color(0xFF0288D1),
            Color(0xFFF7D1A1)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(20.dp),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.93f)),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Icono superior
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        tint = Color(0xFF0288D1),
                        modifier = Modifier.size(68.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Registro",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0288D1)
                )

                Spacer(Modifier.height(24.dp))

                // Nombre
                StyledOutlinedTextField(
                    value = nombre,
                    placeholder = "Nombre completo",
                    onValueChange = { nombre = it }
                )

                Spacer(Modifier.height(12.dp))

                // Email
                StyledOutlinedTextField(
                    value = email,
                    placeholder = "Email",
                    onValueChange = { email = it }
                )

                Spacer(Modifier.height(12.dp))

                // Contraseña
                PasswordTextField(
                    value = pass,
                    placeholder = "Contraseña",
                    show = showPass,
                    onShowChange = { showPass = it },
                    onValueChange = { pass = it }
                )

                Spacer(Modifier.height(12.dp))

                // Confirmar contraseña
                PasswordTextField(
                    value = confirmPass,
                    placeholder = "Confirmar contraseña",
                    show = showConfirmPass,
                    onShowChange = { showConfirmPass = it },
                    onValueChange = { confirmPass = it }
                )

                Spacer(Modifier.height(16.dp))

                if (!errorMessage.isNullOrEmpty()) {
                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                }

                if (registerError != null) {
                    Text(registerError!!, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(16.dp))

                // BOTÓN GRADIENTE
                Button(
                    onClick = {
                        if (pass != confirmPass) {
                            registerError = "Las contraseñas no coinciden"
                            return@Button
                        }

                        scope.launch {
                            vm.register(nombre, email, pass) { user ->
                                if (user != null) {
                                    session.saveSession(user.id!!, user.email, user.nombre)
                                    nav.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Register.route) { inclusive = true }
                                    }
                                } else {
                                    registerError = "Error al registrar usuario"
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF0288D1),
                                    Color(0xFFF7A1A1)
                                )
                            )
                        ),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Registrar",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                TextButton(
                    onClick = { nav.navigate(Screen.Login.route) }
                ) {
                    Text(
                        "¿Ya tienes cuenta? Inicia sesión",
                        color = Color(0xFF0288D1),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun StyledOutlinedTextField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0288D1),
            unfocusedBorderColor = Color.LightGray,
        )
    )
}

@Composable
fun PasswordTextField(
    value: String,
    placeholder: String,
    show: Boolean,
    onShowChange: (Boolean) -> Unit,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 14.sp) },
        visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = { onShowChange(!show) }) {
                Icon(
                    imageVector = if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0288D1),
            unfocusedBorderColor = Color.LightGray,
        )
    )
}

