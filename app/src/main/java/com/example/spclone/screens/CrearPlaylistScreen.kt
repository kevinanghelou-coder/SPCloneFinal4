package com.example.spclone.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearPlaylistScreen(
    navController: NavController,
    onBack: () -> Boolean
) {
    var playlistName by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val userId = FirebaseAuth.getInstance().currentUser?.uid
    val database = FirebaseDatabase.getInstance()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Playlist", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Ponle un nombre a tu playlist",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = playlistName,
                onValueChange = { playlistName = it },
                placeholder = { Text("Nombre de la playlist", color = Color.LightGray) },
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (playlistName.isBlank()) return@Button
                    if (userId == null) {
                        navController.navigate("login")
                        return@Button
                    }

                    isSaving = true
                    val playlistsRef = database.getReference("users/$userId/playlists")
                    val newPlaylistRef = playlistsRef.push()
                    val playlistId = newPlaylistRef.key ?: return@Button

                    val playlistData = mapOf(
                        "id" to playlistId,
                        "name" to playlistName,
                        "songs" to emptyList<String>()
                    )

                    newPlaylistRef.setValue(playlistData)
                        .addOnSuccessListener {
                            val encodedName = URLEncoder.encode(playlistName, StandardCharsets.UTF_8.toString())
                            val encodedAlbum = URLEncoder.encode("Éxitos Perú", StandardCharsets.UTF_8.toString())
                            navController.navigate("editar_playlist/$playlistId/$encodedName/$encodedAlbum")
                        }
                        .addOnFailureListener {
                            isSaving = false
                        }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                enabled = !isSaving && playlistName.isNotBlank()
            ) {
                Text(
                    text = if (isSaving) "Guardando..." else "Crear",
                    color = Color.White
                )
            }
        }
    }
}
