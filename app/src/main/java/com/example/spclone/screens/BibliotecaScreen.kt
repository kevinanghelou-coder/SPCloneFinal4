package com.example.spclone.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

data class Playlist(
  val id: String = "",
  val name: String = "",
  val imageUrl: String = "",
  val songs: Map<String, String> = emptyMap()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliotecaScreen(
  navController: NavController,
  onBack: () -> Unit
) {
  val userId = FirebaseAuth.getInstance().currentUser?.uid
  val playlistsRef = FirebaseDatabase.getInstance().getReference("users/$userId/playlists")
  var playlists by remember { mutableStateOf<List<Playlist>>(emptyList()) }

  // 🔄 Escuchar cambios en Firebase
  LaunchedEffect(userId) {
    playlistsRef.addValueEventListener(object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        val list = snapshot.children.mapNotNull { playlistSnapshot ->
          val id = playlistSnapshot.key ?: return@mapNotNull null
          val name = playlistSnapshot.child("name").getValue(String::class.java) ?: "Sin nombre"
          val songsMap = playlistSnapshot.child("songs").children.associate {
            it.key.orEmpty() to it.getValue(String::class.java).orEmpty()
          }

          val firstSong = songsMap.values.firstOrNull()
          val imageUrl = firstSong
            ?.split(" - ")
            ?.getOrNull(4) // imageUrl está en el 5to campo
            ?.takeIf { it.startsWith("http") }
            ?: ""

          Playlist(id, name, imageUrl, songsMap)
        }
        playlists = list
      }

      override fun onCancelled(error: DatabaseError) {
        println("Error al cargar biblioteca: ${error.message}")
      }
    })
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text("Tu Biblioteca", color = Color.White, fontWeight = FontWeight.Bold)
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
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
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(horizontal = 16.dp)
    ) {
      if (playlists.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Text("No tienes playlists aún.", color = Color.Gray, fontSize = 16.sp)
        }
      } else {
        Text(
          text = "Recientes",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          items(playlists) { playlist ->
            PlaylistItem(
              playlist = playlist,
              onClick = {
                val encodedName = java.net.URLEncoder.encode(playlist.name, "UTF-8")
                navController.navigate("editar_playlist/${playlist.id}/$encodedName/Todas")
              }
            )
          }
        }
      }
    }
  }
}

@Composable
fun PlaylistItem(
  playlist: Playlist,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() },
    verticalAlignment = Alignment.CenterVertically
  ) {
    val imageUrl = if (playlist.imageUrl.isNotBlank())
      playlist.imageUrl
    else
      "https://cdn-icons-png.flaticon.com/512/727/727245.png" // Imagen por defecto

    Surface(
      shape = RoundedCornerShape(8.dp),
      color = Color.DarkGray,
      modifier = Modifier.size(64.dp)
    ) {
      Image(
        painter = rememberAsyncImagePainter(imageUrl),
        contentDescription = "Imagen de Playlist",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = playlist.name,
        color = Color.White,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
      )

      val songCount = playlist.songs.size
      Text(
        text = "Playlist • $songCount ${if (songCount == 1) "canción" else "canciones"}",
        color = Color.LightGray,
        fontSize = 13.sp
      )
    }
  }
}
