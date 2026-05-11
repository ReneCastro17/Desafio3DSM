package com.example.desafio3.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desafio3.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthSuccess: (String) -> Unit
) {
    val authState by viewModel.authState.collectAsState()

    var isRegistering by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var aniosExperiencia by remember { mutableStateOf("") }
    var tituloAcademico by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("CANDIDATO") }

    LaunchedEffect(authState) {
        if (authState is AuthViewModel.AuthState.Success) {
            val user = (authState as AuthViewModel.AuthState.Success).user
            onAuthSuccess(user?.rol ?: "CANDIDATO")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isRegistering) Icons.Default.AccountCircle else Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isRegistering) "Nueva Cuenta" else "Bienvenido",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (authState is AuthViewModel.AuthState.Error) {
                Text(
                    text = (authState as AuthViewModel.AuthState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            CustomInputField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(12.dp))

            CustomInputField(
                value = password,
                onValueChange = { password = it },
                label = "Contraseña",
                icon = Icons.Default.Lock,
                isPassword = true
            )

            AnimatedVisibility(visible = isRegistering) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomInputField(value = nombre, onValueChange = { nombre = it }, label = "Nombre", icon = Icons.Default.Person)
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomInputField(value = apellido, onValueChange = { apellido = it }, label = "Apellido", icon = Icons.Default.Person)
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomInputField(
                        value = aniosExperiencia,
                        onValueChange = { if (it.all { char -> char.isDigit() }) aniosExperiencia = it },
                        label = "Años de experiencia",
                        icon = Icons.Default.Timeline,
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomInputField(value = tituloAcademico, onValueChange = { tituloAcademico = it }, label = "Título académico", icon = Icons.Default.School)

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            selected = rolSeleccionado == "CANDIDATO",
                            onClick = { rolSeleccionado = "CANDIDATO" },
                            label = { Text("Candidato") }
                        )
                        FilterChip(
                            selected = rolSeleccionado == "ENTREVISTADOR",
                            onClick = { rolSeleccionado = "ENTREVISTADOR" },
                            label = { Text("Reclutador") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (authState is AuthViewModel.AuthState.Loading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (isRegistering) {
                            viewModel.register(
                                email,
                                password,
                                nombre,
                                apellido,
                                rolSeleccionado,
                                aniosExperiencia.toIntOrNull() ?: 0,
                                tituloAcademico
                            )
                        } else {
                            viewModel.login(email, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isRegistering) "Registrar" else "Ingresar")
                }
            }

            TextButton(onClick = { isRegistering = !isRegistering }) {
                Text(if (isRegistering) "¿Ya tienes cuenta? Logueate" else "¿No tienes cuenta? Regístrate")
            }
        }
    }
}

@Composable
fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}
