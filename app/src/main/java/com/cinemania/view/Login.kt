package com.cinemania.view

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode.Companion.Clamp

// Composable de Login moderno siguiendo Material Design (Material3) con tema cinematográfico
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onLogin: (email: String, password: String) -> Unit,
    onRegisterClick: () -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val passwordVisible = remember { mutableStateOf(false) }

    // Validaciones simples
    val isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.value).matches()
    val isPasswordValid = password.value.length >= 4
    val canSubmit = isEmailValid && isPasswordValid && !isLoading

    // Gradiente para botón/encabezado
    val accentGradient = Brush.linearGradient(listOf(Color(0xFFff8a65), Color(0xFFd84315)), start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(300f, 300f), tileMode = TileMode.Clamp)

    CinematicBackground(modifier = Modifier.fillMaxSize())

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .shadow(12.dp)
        ) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .animateContentSize(animationSpec = tween(300)),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CINEMANIA",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    )

                Text(text = "Inicia sesión para continuar", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)

                OutlinedTextField(
                    value = email.value,
                    onValueChange = { email.value = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password.value,
                    onValueChange = { password.value = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible.value) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Text(
                            text = if (passwordVisible.value) "Ocultar" else "Mostrar",
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { passwordVisible.value = !passwordVisible.value }
                                .size(48.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                )

                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }

                Button(
                    onClick = { onLogin(email.value.trim(), password.value) },
                    enabled = canSubmit,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(text = "Iniciar sesión")
                }

                TextButton(onClick = onRegisterClick, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "¿No tienes cuenta? Regístrate")
                }

                // Mensajes de ayuda simples
                if (!isEmailValid && email.value.isNotEmpty()) {
                    Text(text = "Introduce un correo válido", color = Color(0xFFef5350))
                } else if (!isPasswordValid && password.value.isNotEmpty()) {
                    Text(text = "La contraseña debe tener al menos 4 caracteres", color = Color(0xFFef5350))
                }

                if (!errorMessage.isNullOrEmpty()) {
                    Text(text = errorMessage, color = Color(0xFFb00020))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    LoginScreen(onLogin = { _, _ -> /* preview */ }, onRegisterClick = { /* preview */ })
}
