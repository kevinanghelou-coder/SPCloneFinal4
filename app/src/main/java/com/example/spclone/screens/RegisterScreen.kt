package com.example.spclone.screens

// --- IMPORTS NECESARIOS ---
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
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
  onRegisterSuccess: () -> Unit,   // Callback cuando el registro es exitoso
  onNavigateToLogin: () -> Unit    // Callback para navegar de vuelta al login
) {
  // --- ESTADOS DE LA PANTALLA ---
  var email by remember { mutableStateOf("") }                      // Correo ingresado
  var password by remember { mutableStateOf("") }                  // Contraseña ingresada
  var errorMessage by remember { mutableStateOf<String?>(null) }  // Mensaje de error (si hay)

  // Contenedor principal centrado con fondo negro
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(SpotifyBlack),
    contentAlignment = Alignment.Center
  ) {
    // Columna vertical que contiene los elementos del formulario
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Título de la pantalla
      Text(
        text = "Crear Cuenta",
        style = MaterialTheme.typography.headlineLarge,
        color = SpotifyWhite
      )

      Spacer(modifier = Modifier.height(32.dp))

      // Campo para ingresar el correo electrónico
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

      // Campo para ingresar la contraseña
      OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Contraseña", color = SpotifyWhite) },
        visualTransformation = PasswordVisualTransformation(), // Oculta caracteres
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

      // Botón para registrarse
      Button(
        onClick = {
          // Verifica que los campos no estén vacíos
          if (email.isNotBlank() && password.isNotBlank()) {
            // Intenta crear el usuario con Firebase Auth
            FirebaseAuth.getInstance()
              .createUserWithEmailAndPassword(email, password)
              .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                  // 👉 Si el usuario fue creado, guardamos info en Firestore
                  val db = FirebaseFirestore.getInstance()
                  val userData = mapOf(
                    "email" to email,
                    "followers" to listOf<String>(),   // Lista vacía por defecto
                    "following" to listOf<String>(),  // Igual
                    "playlists" to listOf<String>()   // Y también
                  )
                  db.collection("users").document(user.uid)
                    .set(userData)
                    .addOnSuccessListener {
                      // Todo salió bien
                      errorMessage = null
                      onRegisterSuccess()
                    }
                    .addOnFailureListener {
                      // Falló al guardar en Firestore
                      errorMessage = "Error al guardar en Firestore: ${it.message}"
                    }
                }
              }
              .addOnFailureListener {
                // Falló al crear el usuario
                errorMessage = "Error de autenticación: ${it.message}"
              }
          } else {
            // Campos vacíos: mostramos error
            errorMessage = "Todos los campos son obligatorios"
          }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
          containerColor = SpotifyGreen,
          contentColor = SpotifyBlack
        )
      ) {
        Text("Registrarse", color = SpotifyWhite)
      }

      // Si hay error, lo mostramos debajo del botón
      errorMessage?.let {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = it, color = MaterialTheme.colorScheme.error)
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Botón de texto para ir a la pantalla de login
      TextButton(onClick = onNavigateToLogin) {
        Text("¿Ya tienes una cuenta? Inicia sesión", color = SpotifyGreen)
      }
    }
  }
}
