package com.example.spclone.screens

// --- IMPORTS NECESARIOS ---
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
  onBack: () -> Unit,                      // Acción para volver (aún no tiene ícono)
  onNavigateToAddFriends: () -> Unit       // Acción al tocar "Añadir amigos"
) {
  // Obtener usuario actual desde Firebase Auth
  val user = FirebaseAuth.getInstance().currentUser
  val userEmail = user?.email ?: "usuario@email.com"               // Email mostrado
  val userInitial = userEmail.firstOrNull()?.uppercase() ?: "U"    // Inicial mostrada en avatar

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("", color = Color.White) },            // Título vacío
        navigationIcon = {
          IconButton(onClick = onBack) {
            // Aquí puedes agregar un ícono de flecha para volver
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.Black
        )
      )
    },
    containerColor = Color.Black
  ) { padding ->

    // Contenido principal de la pantalla
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(16.dp)
    ) {
      // --- AVATAR Y CORREO DEL USUARIO ---
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 24.dp)
      ) {
        // Avatar circular con inicial
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFB36F45)),   // Color tipo bronce
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = userInitial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Email y texto adicional "Ver perfil"
        Column {
          Text(userEmail, color = Color.White, fontWeight = FontWeight.Bold)
          Text("Ver perfil", color = Color.Gray, fontSize = 13.sp)
        }
      }

      Divider(color = Color.DarkGray)
      Spacer(modifier = Modifier.height(16.dp))

      // --- OPCIONES DE MENÚ ---
      ProfileOption(title = "Mejorar tu plan")                  // Placeholder
      ProfileOption(title = "Novedades")                        // Placeholder
      ProfileOption(title = "Añadir amigos", onClick = onNavigateToAddFriends) // Abre pantalla de agregar amigos
      ProfileOption(title = "Recientes")                        // Placeholder
      ProfileOption(title = "Configuración y privacidad")       // Placeholder
    }
  }
}

// Composable reutilizable para cada ítem del menú del perfil
@Composable
fun ProfileOption(
  title: String,
  badge: String? = null,         // Opcional: para mostrar algo como "Nuevo"
  onClick: () -> Unit = {}       // Acción al hacer clic
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }          // Detecta clic
      .padding(vertical = 12.dp),       // Espaciado interno
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      title,
      color = Color.White,
      fontSize = 16.sp,
      fontWeight = FontWeight.Normal
    )

    Spacer(modifier = Modifier.weight(1f)) // Empuja el badge a la derecha

    // Si hay badge, lo mostramos
    if (badge != null) {
      Box(
        modifier = Modifier
          .background(Color(0xFFB0C4DE), RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = badge,
          color = Color.Black,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}
