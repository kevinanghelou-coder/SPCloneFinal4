package com.example.spclone.screens

// --- IMPORTS ---
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch

// --- MINI PLAYER COMPONENTE barra inferior que muestra al dar click en una canción---
@Composable
fun MiniPlayer(
  viewModel: PlayerViewModel,     // ViewModel que gestiona el estado de la canción actual
  onExpand: () -> Unit            // Acción al hacer click en el MiniPlayer (abrir pantalla completa)
) {
  // Obtiene la canción actual desde el ViewModel; si no hay, no renderiza nada
  val song = viewModel.currentSong ?: return

  // Contexto de Android (para cargar recursos, obtener colores, etc.)
  val context = LocalContext.current

  // Color de fondo del MiniPlayer (se calcula dinámicamente)
  var bgColor by remember { mutableStateOf(Color(0xFF1C1C1C)) }

  // Scope para lanzar corutinas
  val scope = rememberCoroutineScope()

  // Cuando cambia la imagen de la canción, extrae su color dominante
  LaunchedEffect(song.imageUrl) {
    scope.launch {
      // Utiliza función personalizada para obtener el color dominante desde la URL de la imagen
      bgColor = getDominantColorFromUrl(context, song.imageUrl)
    }
  }

  // Contenedor principal del MiniPlayer
  Surface(
    color = bgColor, // Color de fondo dinámico
    modifier = Modifier
      .fillMaxWidth() // Ocupa todo el ancho disponible
      .clickable { onExpand() } // Al hacer click se abre el reproductor completo
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      // Imagen del álbum o canción
      Image(
        painter = rememberAsyncImagePainter(song.imageUrl),
        contentDescription = null,
        modifier = Modifier
          .size(48.dp)
          .padding(end = 8.dp)
      )

      // Título y artista de la canción actual
      Column(
        modifier = Modifier
          .weight(1f) // Toma todo el espacio disponible entre imagen y controles
      ) {
        Text(
          text = song.title,         // Título de la canción
          color = Color.White,
          fontSize = 14.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis // Acorta texto si es muy largo
        )
        Text(
          text = song.artist,        // Nombre del artista
          color = Color.LightGray,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      // Fila de botones: anterior, play/pause, siguiente
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
      ) {
        // Botón: Anterior canción
        IconButton(onClick = { viewModel.playPrevious() }) {
          Icon(
            imageVector = Icons.Default.SkipPrevious,
            contentDescription = "Anterior",
            tint = Color.White
          )
        }

        // Botón: Play o Pause (dependiendo del estado actual)
        IconButton(onClick = {
          if (viewModel.isPlaying) viewModel.pause()
          else viewModel.resume()
        }) {
          Icon(
            imageVector = if (viewModel.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = "Play/Pause",
            tint = Color.White
          )
        }

        // Botón: Siguiente canción
        IconButton(onClick = { viewModel.playNext() }) {
          Icon(
            imageVector = Icons.Default.SkipNext,
            contentDescription = "Siguiente",
            tint = Color.White
          )
        }
      }
    }
  }
}
