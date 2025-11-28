package com.example.spclone.screens

// --- IMPORTS NECESARIOS ---
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.launch

// Modelo de datos para representar una playlist compartida
data class SharedPlaylist(
  val id: String = "",
  val name: String = "",
  val songs: Map<String, String> = emptyMap(), // ID de canción -> nombre
  val visibility: String = "private",          // "public" o "private"
  val ownerUid: String = ""                    // Usuario que la creó
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPlaylistsScreen(
  userId: String,                        // UID del usuario a mostrar
  userEmail: String,                    // Correo del usuario a mostrar
  onBack: () -> Unit,                   // Acción para volver atrás
  playerViewModel: PlayerViewModel? = null,
  onNavigateToBiblioteca: () -> Unit = {} // Ir a biblioteca cuando se sigue una playlist
) {
  // Estados locales
  var playlists by remember { mutableStateOf<List<SharedPlaylist>>(emptyList()) }
  var sharedPlaylists by remember { mutableStateOf<List<SharedPlaylist>>(emptyList()) }
  var isLoading by remember { mutableStateOf(true) }

  val db = FirebaseDatabase.getInstance().reference
  val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
  val isOwner = userId == currentUserUid // ¿Estoy viendo mis propias playlists?
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  // ✅ Cargar playlists del usuario
  LaunchedEffect(userId) {
    db.child("users").child(userId).child("playlists")
      .addListenerForSingleValueEvent(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
          val result = snapshot.children.mapNotNull { p ->
            val name = p.child("name").getValue(String::class.java) ?: return@mapNotNull null
            val id = p.key ?: return@mapNotNull null
            val songs = p.child("songs").children.associate {
              it.key.orEmpty() to it.getValue(String::class.java).orEmpty()
            }
            val visibility = p.child("visibility").getValue(String::class.java) ?: "private"

            // Solo mostrar playlists privadas si soy el dueño
            if (!isOwner && visibility != "public") return@mapNotNull null

            SharedPlaylist(
              id = id,
              name = name,
              songs = songs,
              visibility = visibility,
              ownerUid = userId
            )
          }
          playlists = result
          isLoading = false
        }

        override fun onCancelled(error: DatabaseError) {
          isLoading = false
          println("❌ Error: ${error.message}")
        }
      })
  }

  // ✅ Cargar playlists compartidas contigo
  LaunchedEffect(currentUserUid) {
    if (isOwner) {
      db.child("users").child(currentUserUid).child("sharedWithMe")
        .addListenerForSingleValueEvent(object : ValueEventListener {
          override fun onDataChange(snapshot: DataSnapshot) {
            val shared = mutableListOf<SharedPlaylist>()

            snapshot.children.forEach { friendSnapshot ->
              val friendUid = friendSnapshot.key ?: return@forEach

              db.child("users").child(friendUid).child("playlists")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                  override fun onDataChange(playlistSnapshot: DataSnapshot) {
                    playlistSnapshot.children.forEach { p ->
                      val name = p.child("name").getValue(String::class.java) ?: return@forEach
                      val id = p.key ?: return@forEach
                      val visibility = p.child("visibility").getValue(String::class.java) ?: "private"
                      val songs = p.child("songs").children.associate {
                        it.key.orEmpty() to it.getValue(String::class.java).orEmpty()
                      }

                      shared.add(
                        SharedPlaylist(
                          id = id,
                          name = name,
                          songs = songs,
                          visibility = visibility,
                          ownerUid = friendUid
                        )
                      )
                    }

                    sharedPlaylists = shared
                  }

                  override fun onCancelled(error: DatabaseError) {}
                })
            }
          }

          override fun onCancelled(error: DatabaseError) {}
        })
    }
  }

  // --- UI DE LA PANTALLA ---
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Playlists de $userEmail", color = Color.White) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
      )
    },
    bottomBar = {
      playerViewModel?.currentSong?.let {
        MiniPlayer(viewModel = playerViewModel, onExpand = {})
      }
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
    containerColor = Color.Black
  ) { padding ->

    // Contenido principal
    Column(
      modifier = Modifier
        .padding(padding)
        .padding(16.dp)
    ) {
      if (isLoading) {
        // Cargando...
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = Color(0xFF1DB954))
        }
      } else {
        // Listas cargadas
        LazyColumn(verticalArrangement = Arrangement.spacedBy(24.dp)) {

          // --- PLAYLISTS DEL USUARIO ---
          if (playlists.isNotEmpty()) {
            item {
              Text(
                text = if (isOwner) "Tus playlists" else "Playlists públicas",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            items(playlists) { playlist ->
              PlaylistCard(playlist = playlist, playerViewModel = playerViewModel)
            }
          }

          // --- PLAYLISTS COMPARTIDAS CONTIGO ---
          if (sharedPlaylists.isNotEmpty()) {
            item {
              Text(
                " Compartidas contigo",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            items(sharedPlaylists) { playlist ->
              SharedPlaylistCard(
                playlist = playlist,
                currentUserUid = currentUserUid,
                db = db,
                playerViewModel = playerViewModel,
                onFollowed = {
                  scope.launch {
                    snackbarHostState.showSnackbar("Playlist añadida a tu biblioteca 🎵")
                    onNavigateToBiblioteca()
                  }
                }
              )
            }
          }
        }
      }
    }
  }
}

// --- COMPONENTE: PlaylistCard para mostrar una playlist ---
@Composable
fun PlaylistCard(
  playlist: SharedPlaylist,
  playerViewModel: PlayerViewModel?
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(Color(0xFF121212))
      .padding(12.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFF1DB954))
      Spacer(modifier = Modifier.width(8.dp))
      Text(playlist.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (playlist.songs.isEmpty()) {
      Text("Sin canciones.", color = Color.Gray, fontSize = 14.sp)
    } else {
      playlist.songs.values.forEach { value ->
        Text("• $value", color = Color.White, fontSize = 14.sp)
      }
    }

    Divider(color = Color.DarkGray, modifier = Modifier.padding(top = 12.dp))
  }
}

// --- COMPONENTE: Tarjeta para playlists compartidas ---
@Composable
fun SharedPlaylistCard(
  playlist: SharedPlaylist,
  currentUserUid: String,
  db: DatabaseReference,
  playerViewModel: PlayerViewModel?,
  onFollowed: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(Color(0xFF121212))
      .padding(12.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFF1DB954))
      Spacer(modifier = Modifier.width(8.dp))
      Text(playlist.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (playlist.songs.isEmpty()) {
      Text("Sin canciones.", color = Color.Gray, fontSize = 14.sp)
    } else {
      playlist.songs.values.forEach { value ->
        Text("• $value", color = Color.White, fontSize = 14.sp)
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Si es pública, muestra botón para seguir
    if (playlist.visibility == "public") {
      Button(
        onClick = {
          val newRef = db.child("users/$currentUserUid/playlists").push()
          val data = mapOf(
            "id" to newRef.key,
            "name" to playlist.name,
            "songs" to playlist.songs,
            "visibility" to "private"
          )
          newRef.setValue(data)
          onFollowed()
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
      ) {
        Text("Seguir playlist", color = Color.White)
      }
    } else {
      Text("Privada ", color = Color.Gray, fontSize = 13.sp)
    }

    Divider(color = Color.DarkGray, modifier = Modifier.padding(top = 12.dp))
  }
}
