// pantalla de login
package com.example.spclone.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.spclone.ui.theme.SpotifyBlack
import com.example.spclone.ui.theme.SpotifyGreen
import com.example.spclone.ui.theme.SpotifyWhite
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
  onLoginSuccess: () -> Unit,           // cuando el login es exitoso
  onNavigateToRegister: () -> Unit      // para navegar al registro
) {
  // Estado del correo ingresado
  var email by remember { mutableStateOf("") }

  // Estado de la contraseña ingresada
  var password by remember { mutableStateOf("") }

  // Estado para mostrar mensajes de error
  var errorMessage by remember { mutableStateOf<String?>(null) }

  // Layout principal centrado en la pantalla con fondo negro estilo Spotify
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(SpotifyBlack),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Título de la pantalla
      Text(
        text = "Iniciar Sesión",
        style = MaterialTheme.typography.headlineLarge,
        color = SpotifyWhite
      )

      Spacer(modifier = Modifier.height(32.dp))

      // Campo de texto para correo electrónico
      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Correo Electrónico", color = SpotifyWhite) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = SpotifyWhite,
          unfocusedBorderColor = SpotifyWhite,
          cursorColor = SpotifyWhite,
          focusedLabelColor = SpotifyWhite,
          unfocusedLabelColor = SpotifyWhite,
          focusedTextColor = SpotifyWhite,
          unfocusedTextColor = SpotifyWhite
        )
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Campo de texto para contraseña (oculta los caracteres)
      OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Contraseña", color = SpotifyWhite) },
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = SpotifyWhite,
          unfocusedBorderColor = SpotifyWhite,
          cursorColor = SpotifyWhite,
          focusedLabelColor = SpotifyWhite,
          unfocusedLabelColor = SpotifyWhite,
          focusedTextColor = SpotifyWhite,
          unfocusedTextColor = SpotifyWhite
        )
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Botón de login
      Button(
        onClick = {
          // Verifica si los campos están completos
          if (email.isNotBlank() && password.isNotBlank()) {
            // Llama a Firebase para hacer login con email y password
            FirebaseAuth.getInstance()
              .signInWithEmailAndPassword(email, password)
              .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                  // Login exitoso
                  errorMessage = null
                  onLoginSuccess()
                } else {
                  // Muestra mensaje de error si falla el login
                  errorMessage = "Error: ${task.exception?.message}"
                }
              }
          } else {
            // Campos vacíos: muestra advertencia
            errorMessage = "Todos los campos son obligatorios"
          }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
          containerColor = SpotifyGreen,
          contentColor = SpotifyBlack
        )
      ) {
        Text("Iniciar Sesión", color = SpotifyWhite)
      }

      // Si hay error, se muestra debajo del botón
      errorMessage?.let {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = it, color = MaterialTheme.colorScheme.error)
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Botón de texto para navegar al registro
      TextButton(onClick = onNavigateToRegister) {
        Text("¿No tienes una cuenta? Regístrate", color = SpotifyGreen)
      }
    }
  }
}
// Resumen del flujo de login
//
//✅ Se crean estados locales para email, password y mensajes de error
//
//🧾 Se muestran campos para ingresar email y contraseña (con diseño personalizado)
//
//🔐 Al hacer click en "Iniciar Sesión", se verifica que los campos no estén vacíos
//
//🚀 Se llama a Firebase Authentication para autenticar el usuario
//
//🎯 Si el login es exitoso → llama a onLoginSuccess()
//
//⚠️ Si hay error → se muestra el mensaje en rojo
//
//➕ Hay un botón que lleva a la pantalla de registro
