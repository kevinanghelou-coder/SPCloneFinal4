package com.example.spclone.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendsScreen(
  onBack: () -> Unit,
  playerViewModel: PlayerViewModel,
  onNavigateToUserPlaylists: (String, String) -> Unit
) {
  val currentUser = FirebaseAuth.getInstance().currentUser
  val currentUserUid = currentUser?.uid ?: ""
  val currentUserEmail = currentUser?.email ?: "Tu cuenta"

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  var searchQuery by remember { mutableStateOf("") }
  val following = remember { mutableStateListOf<String>() }

  val staticUserMap = mapOf(
    "clase@gmail.com" to "vu8e1114o8eOKKAayc0Q8nxvKcZ2",
    "prueba@gmail.com" to "vu8e1114o8eOKKAayc0Q8nxvKcZ2",
    "ymlm@gmail.com" to "QSts4UqwmmaAP4TFHorDZtw7alM2",
    "carlos@gmail.com" to "f5bE7CgVZZYymfGpS1Nj6t8fDAy1"
  )

  val userMap = remember { mutableStateMapOf<String, String>() }

  val combinedUserMap = remember(userMap) {
    userMap.toMutableMap().apply { putAll(staticUserMap) }
  }

  // Cargar usuarios de Firebase
  LaunchedEffect(Unit) {
    val db = FirebaseDatabase.getInstance().getReference("users")
    db.addListenerForSingleValueEvent(object : ValueEventListener {
      override fun onDataChange(snapshot: DataSnapshot) {
        userMap.clear()
        for (child in snapshot.children) {
          val email = child.child("email").getValue(String::class.java)
          val uid = child.key
          if (!email.isNullOrBlank() && !uid.isNullOrBlank() && uid != currentUserUid) {
            userMap[email] = uid
          }
        }
      }

      override fun onCancelled(error: DatabaseError) {
        println("❌ Error al cargar usuarios: ${error.message}")
      }
    })
  }

  // Cargar seguidos
  LaunchedEffect(currentUserUid) {
    if (currentUserUid.isNotBlank()) {
      val dbRef = FirebaseDatabase.getInstance()
        .getReference("users/$currentUserUid/following")

      dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
          following.clear()
          for (child in snapshot.children) {
            val email = child.getValue(String::class.java)
            if (!email.isNullOrBlank()) {
              following.add(email)
            }
          }
        }

        override fun onCancelled(error: DatabaseError) {
          println("❌ Firebase error: ${error.message}")
        }
      })
    }
  }

  // Filtro activo
  val filteredUsers = if (searchQuery.isNotBlank()) {
    combinedUserMap.keys.filter {
      it.contains(searchQuery, ignoreCase = true)
    }
  } else emptyList()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Añadir amigos", color = Color.White) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
      )
    },
    bottomBar = {
      playerViewModel.currentSong?.let {
        MiniPlayer(viewModel = playerViewModel, onExpand = {})
      }
    },
    containerColor = Color.Black,
    snackbarHost = { SnackbarHost(snackbarHostState) }
  ) { padding ->
    Column(
      modifier = Modifier
        .padding(padding)
        .padding(16.dp)
    ) {
      // 🔍 Buscador
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        label = { Text("Buscar por email") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = Color(0xFF1DB954),
          unfocusedBorderColor = Color.White,
          focusedLabelColor = Color(0xFF1DB954),
          unfocusedLabelColor = Color.White,
          cursorColor = Color.White
        )
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Lista filtrada
      if (filteredUsers.isNotEmpty()) {
        LazyColumn {
          items(filteredUsers) { email ->
            val isFollowing = following.contains(email)
            val uid = combinedUserMap[email]

            FriendRow(
              email = email,
              isFollowing = isFollowing,
              showShare = false,
              onFollowClick = {
                if (!isFollowing && currentUserUid.isNotBlank()) {
                  val db = FirebaseDatabase.getInstance()
                    .getReference("users/$currentUserUid/following")

                  db.push().setValue(email)
                    .addOnSuccessListener {
                      following.add(email)
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar("Ahora sigues a $email")
                      }
                    }
                    .addOnFailureListener {
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar("❌ Error al seguir a $email")
                      }
                    }
                }
              },
              onShareClick = {}
            )
          }
        }
      } else if (searchQuery.isNotBlank()) {
        Text(
          text = "No se encontraron usuarios con ese correo.",
          color = Color.Gray,
          modifier = Modifier.padding(top = 16.dp)
        )
      }

      // ✅ Lista de usuarios que sigues
      if (following.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        Text("Siguiendo:", color = Color.White, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))

        following.forEach { email ->
          val uid = combinedUserMap[email]

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Person,
              contentDescription = "Usuario",
              tint = Color.White,
              modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
              text = email,
              color = Color.White,
              modifier = Modifier.weight(1f)
            )

            Button(
              onClick = {
                if (!uid.isNullOrBlank()) {
                  val sharedRef = FirebaseDatabase.getInstance()
                    .getReference("users/$uid/sharedWithMe/${currentUserUid}")

                  sharedRef.setValue(true)
                    .addOnSuccessListener {
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar("Compartiste playlist con $email")
                      }
                    }
                    .addOnFailureListener {
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar("❌ Error al compartir con $email")
                      }
                    }

                  onNavigateToUserPlaylists(uid, email)
                } else {
                  coroutineScope.launch {
                    snackbarHostState.showSnackbar("❌ Usuario no encontrado para $email")
                  }
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
            ) {
              Text("Compartir")
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = {
              following.remove(email)
              val dbRef = FirebaseDatabase.getInstance()
                .getReference("users/$currentUserUid/following")

              dbRef.orderByValue().equalTo(email)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                  override fun onDataChange(snapshot: DataSnapshot) {
                    for (child in snapshot.children) {
                      child.ref.removeValue()
                    }
                  }

                  override fun onCancelled(error: DatabaseError) {
                    println("❌ Error al eliminar: ${error.message}")
                  }
                })
            }) {
              Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar",
                tint = Color.Red
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(32.dp))

      Button(
        onClick = {
          if (currentUserUid.isNotEmpty()) {
            onNavigateToUserPlaylists(currentUserUid, currentUserEmail)
          }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
      ) {
        Text("Ver mis playlists", color = Color.White)
      }
    }
  }
}

@Composable
fun FriendRow(
  email: String,
  isFollowing: Boolean,
  showShare: Boolean,
  onFollowClick: () -> Unit,
  onShareClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      Icons.Default.Person,
      contentDescription = "Usuario",
      tint = Color.White,
      modifier = Modifier.size(32.dp)
    )

    Spacer(modifier = Modifier.width(12.dp))

    Text(
      text = email,
      color = Color.White,
      fontSize = 16.sp,
      modifier = Modifier.weight(1f)
    )

    Button(
      onClick = onFollowClick,
      enabled = !isFollowing,
      colors = ButtonDefaults.buttonColors(
        containerColor = if (isFollowing) Color.Gray else Color(0xFF1DB954)
      )
    ) {
      Text(if (isFollowing) "Siguiendo" else "Añadir")
    }

    if (showShare) {
      Spacer(modifier = Modifier.width(8.dp))
      Button(onClick = onShareClick) {
        Text("Compartir")
      }
    }
  }
}
