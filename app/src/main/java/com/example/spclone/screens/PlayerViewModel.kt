package com.example.spclone.screens

// Importaciones necesarias para manejar audio, estados de Compose, corrutinas y DataStore
import android.app.Application
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spclone.storage.VolumePreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// ViewModel que controla TODO lo relacionado con la reproducción musical
class PlayerViewModel(application: Application) : AndroidViewModel(application) {

  // Canción que se está reproduciendo actualmente (null si no hay)
  var currentSong by mutableStateOf<Song?>(null)
    private set

  // Si el reproductor está en reproducción o no
  var isPlaying by mutableStateOf(false)
    private set

  // Posición actual de la reproducción en milisegundos
  var currentPosition by mutableStateOf(0)
    private set

  // Duración total de la canción
  var duration by mutableStateOf(0)
    private set

  // Volumen actual (0f a 1f)
  var currentVolume by mutableStateOf(1f)
    private set

  // MediaPlayer de Android que realiza realmente la reproducción
  private var mediaPlayer: MediaPlayer? = null

  // Handler para actualizar la barra de progreso periódicamente
  private val handler = Handler(Looper.getMainLooper())

  // Cola de canciones para avanzar o retroceder
  private val songsQueue = mutableStateListOf<Song>()

  // Índice de la canción que se está reproduciendo dentro de la cola
  private var currentIndex = 0

  // Contexto del sistema (necesario para DataStore y MediaPlayer)
  private val context = application.applicationContext

  init {
    // Iniciar actualización de progreso continuamente
    startProgressUpdater()

    // Cargar el volumen guardado (DataStore)
    viewModelScope.launch {
      currentVolume = VolumePreferences.getVolume(context).first()
    }
  }

  // Configura una nueva cola de reproducción
  fun setQueue(songs: List<Song>) {
    songsQueue.clear()
    songsQueue.addAll(songs)
  }

  // Inicia la reproducción de una canción específica
  fun play(song: Song) {
    stop() // Detiene reproducción anterior si existía

    // Busca la canción dentro de la cola para actualizar currentIndex
    val index = songsQueue.indexOfFirst { it.title == song.title && it.artist == song.artist }
    if (index != -1) {
      currentIndex = index
    } else {
      // Si la canción no estaba en la cola, la añade al final
      songsQueue.add(song)
      currentIndex = songsQueue.size - 1
    }

    // Actualiza la canción actual
    currentSong = song

    // Convierte links de Google Drive a formato descargable válido
    val finalUrl = transformDriveUrl(song.url)

    // Validación (por si llega un link vacío)
    if (finalUrl.isBlank()) {
      println("⚠️ URL vacía o inválida para la canción: ${song.title}")
      return
    }

    // Intentar reproducir con MediaPlayer
    try {
      mediaPlayer = MediaPlayer().apply {

        // Configura los atributos de audio
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )

        // Asigna la URL de la canción
        setDataSource(finalUrl)

        // Cargar la canción en segundo plano
        prepareAsync()

        // Cuando la canción termina de prepararse...
        setOnPreparedListener {
          it.setVolume(currentVolume, currentVolume) // Aplica volumen guardado
          it.start()                                 // Comienza la reproducción
          this@PlayerViewModel.duration = it.duration
          this@PlayerViewModel.isPlaying = true
        }

        // Cuando la canción termina de reproducirse por completo
        setOnCompletionListener {
          println("🎵 Canción terminada. Reproduciendo siguiente...")
          playNext()
        }

        // Manejo de errores de MediaPlayer
        setOnErrorListener { _, what, extra ->
          println("❌ Error en reproducción: what=$what, extra=$extra")
          stop()
          true
        }
      }
    } catch (e: Exception) {
      println("❌ Excepción al reproducir: ${e.message}")
      e.printStackTrace()
    }
  }

  // Reproduce la siguiente canción en la cola
  fun playNext() {
    if (songsQueue.isNotEmpty()) {
      currentIndex = (currentIndex + 1) % songsQueue.size // Cicla la lista
      play(songsQueue[currentIndex])
    }
  }

  // Reproduce la canción anterior en la cola
  fun playPrevious() {
    if (songsQueue.isNotEmpty()) {
      currentIndex = if (currentIndex - 1 < 0) songsQueue.size - 1 else currentIndex - 1
      play(songsQueue[currentIndex])
    }
  }

  // Pausa la reproducción
  fun pause() {
    mediaPlayer?.pause()
    isPlaying = false
  }

  // Reanuda la reproducción
  fun resume() {
    mediaPlayer?.start()
    isPlaying = true
  }

  // Detiene por completo la reproducción y libera recursos
  fun stop() {
    mediaPlayer?.release()
    mediaPlayer = null
    isPlaying = false
    currentPosition = 0
  }

  // Salta a una posición específica de la canción
  fun seekTo(position: Int) {
    mediaPlayer?.seekTo(position)
    currentPosition = position
  }

  // Actualiza el volumen y lo guarda en DataStore
  fun updateVolume(volume: Float) {
    currentVolume = volume
    mediaPlayer?.setVolume(volume, volume)

    // Guardar volumen en DataStore
    viewModelScope.launch {
      VolumePreferences.saveVolume(context, volume)
    }
  }

  // Actualiza cada 500 ms el progreso de reproducción
  private fun startProgressUpdater() {
    handler.post(object : Runnable {
      override fun run() {
        mediaPlayer?.let {
          if (it.isPlaying) {
            currentPosition = it.currentPosition
            duration = it.duration
          }
        }
        handler.postDelayed(this, 500)
      }
    })
  }

  // Transforma un link de Google Drive en URL descargable válida
  private fun transformDriveUrl(originalUrl: String): String {
    return if (originalUrl.contains("drive.google.com")) {

      // Extrae el ID usando regex
      val regex = Regex("/d/([a-zA-Z0-9_-]+)")
      val match = regex.find(originalUrl)
      val fileId = match?.groups?.get(1)?.value

      // Si encuentra ID, devuelve una URL en formato "descargable"
      if (fileId != null) {
        "https://docs.google.com/uc?export=download&id=$fileId"
      } else {
        println("⚠️ No se pudo extraer el ID del link de Drive")
        ""
      }
    } else {
      originalUrl
    }
  }

  // Overload para reproducir una canción del modelo BuscarCancion
  fun play(buscarCancion: BuscarCancion) {
    val song = Song(
      title = buscarCancion.title,
      artist = buscarCancion.artist,
      duration = buscarCancion.duration,
      url = buscarCancion.id,
      imageUrl = buscarCancion.imageUrl // Usa la imagen real del modelo
    )
    play(song)
  }
}
