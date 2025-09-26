package com.cinemania.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

// Composable de Login moderno siguiendo Material Design (Material3)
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

    Surface(modifier = modifier.padding(16.dp)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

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
                CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
            }

            Button(
                onClick = { onLogin(email.value.trim(), password.value) },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors()
            ) {
                Text(text = "Iniciar sesión")
            }

            TextButton(onClick = onRegisterClick, modifier = Modifier.fillMaxWidth()) {
                Text(text = "¿No tienes cuenta? Regístrate")
            }

            // Mensajes de ayuda simples
            if (!isEmailValid && email.value.isNotEmpty()) {
                Text(text = "Introduce un correo válido", color = Color.Red)
            } else if (!isPasswordValid && password.value.isNotEmpty()) {
                Text(text = "La contraseña debe tener al menos 6 caracteres", color = Color.Red)
            }

            if (!errorMessage.isNullOrEmpty()) {
                Text(text = errorMessage, color = Color.Red)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    LoginScreen(onLogin = { _, _ -> /* preview */ }, onRegisterClick = { /* preview */ })
}
