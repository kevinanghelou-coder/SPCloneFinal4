package com.example.spclone.screens

// --- IMPORTS NECESARIOS ---
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerScreen(
  viewModel: PlayerViewModel,  // ViewModel con la canción actual y estado de reproducción
  onBack: () -> Unit           // Acción para volver a la pantalla anterior
) {
  val song = viewModel.currentSong ?: return // Si no hay canción, no se muestra nada
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  // 🎨 Color dominante del fondo que se anima con cada canción
  var dominantColor by remember { mutableStateOf(Color.Black) }

  val animatedBgColor by animateColorAsState(
    targetValue = dominantColor,                   // Color al que debe animarse
    animationSpec = tween(durationMillis = 600),   // Duración de la animación
    label = "DominantColorAnim"
  )

  // ⚙️ Obtener color dominante de la imagen del álbum
  LaunchedEffect(song.imageUrl) {
    if (song.imageUrl.isNotEmpty()) {
      scope.launch {
        dominantColor = getDominantColorFromUrl(context, song.imageUrl)
      }
    }
  }

  // Estado local para controlar el volumen
  var volume by remember { mutableStateOf(viewModel.currentVolume) }

  // --- UI PRINCIPAL ---
  Scaffold(
    topBar = {
      TopAppBar(
        title = {},
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
      )
    },
    containerColor = animatedBgColor // Fondo que cambia dinámicamente
  ) { padding ->

    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(animatedBgColor)
        .padding(padding)
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(Modifier.height(20.dp))

      // 🎵 Imagen del álbum
      Image(
        painter = rememberAsyncImagePainter(song.imageUrl),
        contentDescription = null,
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .padding(bottom = 16.dp),
        contentScale = ContentScale.Crop
      )

      // 🎶 Título y artista
      Text(
        text = song.title,
        color = Color.White,
        fontSize = 22.sp,
        maxLines = 1,
        textAlign = TextAlign.Center
      )
      Text(
        text = song.artist,
        color = Color.LightGray,
        fontSize = 16.sp,
        textAlign = TextAlign.Center
      )

      Spacer(Modifier.height(16.dp))

      // ⏱️ Tiempo actual y duración total
      Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(formatTime(viewModel.currentPosition), color = Color.White, fontSize = 12.sp)
        Text(formatTime(viewModel.duration), color = Color.White, fontSize = 12.sp)
      }

      // 🎚️ Barra de progreso de la canción
      Slider(
        value = if (viewModel.duration > 0)
          viewModel.currentPosition.toFloat() / viewModel.duration else 0f,
        onValueChange = { newValue ->
          viewModel.seekTo((newValue * viewModel.duration).toInt()) // Cambio manual
        },
        modifier = Modifier.fillMaxWidth(),
        colors = SliderDefaults.colors(
          thumbColor = Color.White,
          activeTrackColor = Color.White,
          inactiveTrackColor = Color.Gray
        )
      )

      Spacer(Modifier.height(24.dp))

      // 🎛️ Controles de reproducción: anterior, play/pause, siguiente
      Row(
        Modifier
          .fillMaxWidth()
          .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.Center
      ) {
        IconButton(onClick = { viewModel.playPrevious() }) {
          Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White)
        }

        IconButton(onClick = {
          if (viewModel.isPlaying) viewModel.pause()
          else viewModel.resume()
        }) {
          Icon(
            imageVector = if (viewModel.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (viewModel.isPlaying) "Pausar" else "Reproducir",
            tint = Color.White,
            modifier = Modifier.size(48.dp) // Botón central más grande
          )
        }

        IconButton(onClick = { viewModel.playNext() }) {
          Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = Color.White)
        }
      }

      // 🔊 Control de volumen
      Text("Volumen", color = Color.White, fontSize = 14.sp)

      Slider(
        value = volume,
        onValueChange = {
          volume = it
          viewModel.updateVolume(it) // Actualiza volumen en ViewModel y en DataStore
        },
        valueRange = 0f..1f,
        steps = 10,
        modifier = Modifier.fillMaxWidth(),
        colors = SliderDefaults.colors(
          thumbColor = Color.White,
          activeTrackColor = Color.White,
          inactiveTrackColor = Color.Gray
        )
      )
    }
  }
}

// 🕒 Función utilitaria para formatear tiempo (milisegundos a mm:ss)
fun formatTime(ms: Int): String {
  val totalSec = ms / 1000
  val min = totalSec / 60
  val sec = totalSec % 60
  return "%d:%02d".format(min, sec)
}
