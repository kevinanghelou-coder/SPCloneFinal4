package com.example.spclone.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.database.*

data class BuscarCancion(
  val id: String = "",
  val title: String = "",
  val artist: String = "",
  val duration: String = "",
  val imageUrl: String = "",
  val url: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarScreen(
  viewModel: PlayerViewModel,
  onBack: () -> Unit,
  onExpandPlayer: () -> Unit
) {
  var query by remember { mutableStateOf("") }
  var allSongs by remember { mutableStateOf<List<BuscarCancion>>(emptyList()) }
  var currentlyPlaying by remember { mutableStateOf<BuscarCancion?>(null) }

  val databaseRef = FirebaseDatabase.getInstance().getReference("albums")

  LaunchedEffect(Unit) {
    databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        val canciones = snapshot.children.flatMap { albumSnapshot ->
          val songsSnapshot = albumSnapshot.child("songs")
          songsSnapshot.children.mapNotNull { songSnapshot ->
            val title = songSnapshot.child("title").getValue(String::class.java)
            val artist = songSnapshot.child("artist").getValue(String::class.java)
            val duration = songSnapshot.child("duration").getValue(String::class.java)
            val url = songSnapshot.child("url").getValue(String::class.java)
            val imageUrl = songSnapshot.child("imageUrl").getValue(String::class.java)

            if (title != null && artist != null && duration != null && url != null && imageUrl != null) {
              BuscarCancion(
                title = title,
                artist = artist,
                duration = duration,
                url = url,
                imageUrl = imageUrl,
                id = url // Puedes usar url como id
              )
            } else null
          }
        }
        allSongs = canciones
      }

      override fun onCancelled(error: DatabaseError) {
        println("❌ Error al cargar canciones: ${error.message}")
      }
    })
  }

  val filteredSongs = allSongs.filter {
    query.isNotBlank() && (
      it.title.contains(query, ignoreCase = true) ||
        it.artist.contains(query, ignoreCase = true)
      )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Buscar", color = Color.White) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
      )
    },
    containerColor = Color.Black
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(16.dp)
    ) {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        label = { Text("🔍 ¿Qué quieres escuchar?") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = Color.White,
          unfocusedBorderColor = Color.Gray,
          cursorColor = Color.White
        )
      )

      Spacer(modifier = Modifier.height(16.dp))

      if (filteredSongs.isEmpty() && query.isNotBlank()) {
        Text("No se encontraron canciones.", color = Color.Gray)
      }

      LazyColumn {
        items(filteredSongs) { song ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                // ✅ Convertir BuscarCancion a Song
                val songToPlay = Song(
                  title = song.title,
                  artist = song.artist,
                  duration = song.duration,
                  url = song.url,
                  imageUrl = song.imageUrl
                )
                viewModel.play(songToPlay)
                currentlyPlaying = song
                onExpandPlayer()
              }
              .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Image(
              painter = rememberAsyncImagePainter(song.imageUrl),
              contentDescription = null,
              modifier = Modifier
                .size(50.dp)
                .padding(end = 10.dp)
            )

            Column(
              modifier = Modifier.weight(1f)
            ) {
              Text(
                text = song.title,
                color = if (currentlyPlaying?.id == song.id) Color(0xFF1DB954) else Color.White,
                fontSize = 16.sp,
                fontWeight = if (currentlyPlaying?.id == song.id) FontWeight.Bold else FontWeight.Normal
              )
              Text(
                text = song.artist,
                color = Color.Gray,
                fontSize = 13.sp
              )
            }

            Text(
              text = song.duration,
              color = Color.Gray,
              fontSize = 13.sp
            )
          }

          Divider(color = Color.DarkGray)
        }
      }
    }
  }
}
