package com.example.spclone.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPlaylistScreen(
  playlistId: String,
  playlistName: String,
  albumTitle: String,
  navController: NavController,
  playerViewModel: PlayerViewModel,
  onExpandPlayer: () -> Unit
) {
  var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
  var showDialog by remember { mutableStateOf(false) }
  var selectedVisibility by remember { mutableStateOf("private") }
  var showVisibilityMenu by remember { mutableStateOf(false) }
  var selectedSong by remember { mutableStateOf<Song?>(null) }
  var showSongOptions by remember { mutableStateOf(false) }

  // ✅ Recuerda si se reprodujo desde el diálogo
  var shouldReopenDialog by rememberSaveable { mutableStateOf(false) }

  val userId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
  val playlistRef = FirebaseDatabase.getInstance().getReference("users/$userId/playlists/$playlistId")

  LaunchedEffect(playlistId) {
    playlistRef.child("visibility").get().addOnSuccessListener {
      selectedVisibility = it.getValue(String::class.java) ?: "private"
    }
  }

  LaunchedEffect(playlistId) {
    playlistRef.child("songs").addValueEventListener(object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        songs = snapshot.children.mapNotNull { child ->
          val value = child.getValue(String::class.java) ?: return@mapNotNull null
          val parts = value.split(" - ")
          if (parts.size >= 5)
            Song(parts[0], parts[1], parts[2], false, parts[3], parts[4])
          else null
        }
      }

      override fun onCancelled(error: DatabaseError) {}
    })
  }

  // ✅ Reabrir buscador si venimos del reproductor
  LaunchedEffect(Unit) {
    if (shouldReopenDialog) {
      showDialog = true
      shouldReopenDialog = false
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(playlistName, color = Color.White) },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
          }
        },
        actions = {
          Box {
            IconButton(onClick = { showVisibilityMenu = true }) {
              Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color.White)
            }

            DropdownMenu(
              expanded = showVisibilityMenu,
              onDismissRequest = { showVisibilityMenu = false },
              modifier = Modifier.background(Color.Black)
            ) {
              Text("Visibilidad de la Playlist", color = Color.Gray, modifier = Modifier.padding(16.dp), fontSize = 13.sp)

              DropdownMenuItem(
                text = {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                      selected = selectedVisibility == "public",
                      onClick = {
                        selectedVisibility = "public"
                        playlistRef.child("visibility").setValue("public")
                        showVisibilityMenu = false
                      }
                    )
                    Text("Pública", color = Color.White)
                  }
                },
                onClick = {}
              )

              DropdownMenuItem(
                text = {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                      selected = selectedVisibility == "private",
                      onClick = {
                        selectedVisibility = "private"
                        playlistRef.child("visibility").setValue("private")
                        showVisibilityMenu = false
                      }
                    )
                    Text("Privada", color = Color.White)
                  }
                },
                onClick = {}
              )

              Divider(color = Color.DarkGray)

              DropdownMenuItem(
                text = { Text("Eliminar Playlist", color = Color.Red) },
                onClick = {
                  playlistRef.removeValue()
                  navController.popBackStack()
                }
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
      )
    },
    bottomBar = {
      playerViewModel.currentSong?.let {
        MiniPlayer(viewModel = playerViewModel, onExpand = onExpandPlayer)
      }
    },
    containerColor = Color.Black
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(16.dp)
    ) {
      Button(
        onClick = { showDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text("Agregar canción desde álbum", color = Color.White)
      }

      Spacer(modifier = Modifier.height(16.dp))

      LazyColumn {
        items(songs) { song ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(
              modifier = Modifier
                .weight(1f)
                .clickable {
                  playerViewModel.play(song)
                  onExpandPlayer()
                }
            ) {
              Text(song.title, color = Color.White)
              Text(song.artist, fontSize = 12.sp, color = Color.Gray)
            }

            Text(song.duration, color = Color.Gray, fontSize = 12.sp)

            IconButton(onClick = {
              selectedSong = song
              showSongOptions = true
            }) {
              Icon(Icons.Default.MoreVert, contentDescription = "Más opciones", tint = Color.White)
            }
          }
        }
      }

      if (showSongOptions && selectedSong != null) {
        ModalBottomSheet(
          onDismissRequest = { showSongOptions = false },
          containerColor = Color(0xFF121212)
        ) {
          Column(Modifier.padding(16.dp)) {
            Text(selectedSong!!.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(selectedSong!!.artist, color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.DarkGray)

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  val value = "${selectedSong!!.title} - ${selectedSong!!.artist} - ${selectedSong!!.duration} - ${selectedSong!!.url} - ${selectedSong!!.imageUrl}"
                  playlistRef.child("songs").orderByValue().equalTo(value)
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                      override fun onDataChange(snapshot: DataSnapshot) {
                        snapshot.children.forEach { it.ref.removeValue() }
                      }

                      override fun onCancelled(error: DatabaseError) {}
                    })
                  showSongOptions = false
                }
                .padding(vertical = 12.dp, horizontal = 16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.White)
              Spacer(modifier = Modifier.width(16.dp))
              Text("Eliminar de esta playlist", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
          }
        }
      }

      if (showDialog) {
        AgregarCancionDialog(
          onDismiss = { showDialog = false },
          onSongSelected = { selectedSong ->
            val value = "${selectedSong.title} - ${selectedSong.artist} - ${selectedSong.duration} - ${selectedSong.url} - ${selectedSong.imageUrl}"
            playlistRef.child("songs").push().setValue(value)
          },
          existingSongs = songs,
          playerViewModel = playerViewModel,
          onExpandPlayer = onExpandPlayer,
          onPlayedFromDialog = {
            shouldReopenDialog = true // ✅ Aquí activamos el regreso
          }
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarCancionDialog(
  onDismiss: () -> Unit,
  onSongSelected: (Song) -> Unit,
  existingSongs: List<Song>,
  playerViewModel: PlayerViewModel,
  onExpandPlayer: () -> Unit,
  onPlayedFromDialog: () -> Unit
) {
  var query by remember { mutableStateOf("") }
  var allSongs by remember { mutableStateOf<List<Song>>(emptyList()) }

  LaunchedEffect(Unit) {
    val dbRef = FirebaseDatabase.getInstance().getReference("albums")
    dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        val canciones = snapshot.children.flatMap { albumSnapshot ->
          albumSnapshot.child("songs").children.mapNotNull { songSnapshot ->
            val title = songSnapshot.child("title").getValue(String::class.java)
            val artist = songSnapshot.child("artist").getValue(String::class.java)
            val duration = songSnapshot.child("duration").getValue(String::class.java)
            val url = songSnapshot.child("url").getValue(String::class.java)
            val imageUrl = songSnapshot.child("imageUrl").getValue(String::class.java)

            if (title != null && artist != null && duration != null && url != null && imageUrl != null) {
              Song(title, artist, duration, false, url, imageUrl)
            } else null
          }
        }
        allSongs = canciones
      }

      override fun onCancelled(error: DatabaseError) {}
    })
  }

  val filteredSongs = if (query.isBlank()) emptyList() else {
    allSongs.filter {
      it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Cerrar", color = Color.White)
      }
    },
    title = {
      Text("Agregar a esta playlist", color = Color.White, fontWeight = FontWeight.Bold)
    },
    containerColor = Color.Black,
    text = {
      Column {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.White) },
          label = { Text("Buscar", color = Color.White) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          colors = TextFieldDefaults.outlinedTextFieldColors(
            containerColor = Color.DarkGray,
            focusedBorderColor = Color(0xFF1DB954),
            unfocusedBorderColor = Color.Gray,
            cursorColor = Color.White,
          )
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
          items(filteredSongs) { song ->
            val isAdded = existingSongs.any {
              it.title == song.title && it.artist == song.artist
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AsyncImage(
                model = song.imageUrl,
                contentDescription = null,
                modifier = Modifier
                  .size(48.dp)
                  .clickable {
                    onPlayedFromDialog() // ✅ Marcamos que se viene desde diálogo
                    playerViewModel.play(song)
                    onExpandPlayer()
                  },
                contentScale = ContentScale.Crop
              )

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(song.title, color = Color.White)
                Text(song.artist, fontSize = 12.sp, color = Color.Gray)
              }

              IconButton(
                onClick = {
                  if (!isAdded) {
                    onSongSelected(song)
                  }
                }
              ) {
                Icon(
                  imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                  contentDescription = null,
                  tint = if (isAdded) Color(0xFF1DB954) else Color.White
                )
              }
            }
          }
        }
      }
    }
  )
}
