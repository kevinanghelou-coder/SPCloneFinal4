package com.example.spclone.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.Firebase
import com.google.firebase.database.database

// ✅ Modelo de canción corregido
data class Song(
    val title: String = "",
    val artist: String = "",
    val duration: String = "",
    val isPlaying: Boolean = false,
    val url: String = "",
    val imageUrl: String = ""
)

data class Album(
    val title: String = "",
    val imageUrl: String = "",
    val songs: List<Song> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    albumTitle: String,
    onBackClick: () -> Unit,
    viewModel: PlayerViewModel,
    onExpandMiniPlayer: () -> Unit
) {
    val songs = getSongsForAlbum(albumTitle)
    val imageUrl = getAlbumImage(albumTitle)
    var currentPlayingSong by remember { mutableStateOf<Song?>(null) }

    // Guardar en Firebase al abrir el álbum
    LaunchedEffect(albumTitle) {
        val album = Album(
            title = albumTitle,
            imageUrl = imageUrl,
            songs = songs
        )

        val db = Firebase.database
        val albumRef = db.getReference("albums").child(albumTitle.replace(" ", "_"))

        albumRef.setValue(album)
            .addOnSuccessListener {
                println("✅ Álbum guardado en Firebase")
            }
            .addOnFailureListener {
                println("Error al guardar álbum: ${it.message}")
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(albumTitle, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        // ✅ MiniPlayer visible al reproducir
        bottomBar = {
            if (viewModel.currentSong != null) {
                MiniPlayer(
                    viewModel = viewModel,
                    onExpand = onExpandMiniPlayer
                )
            }
        },
        containerColor = Color.Black
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                AlbumHeader(albumTitle)
                Spacer(modifier = Modifier.height(16.dp))
            }

            itemsIndexed(songs) { index, song ->
                SongItem(
                    song = song,
                    trackNumber = index + 1,
                    isCurrentlyPlaying = currentPlayingSong?.title == song.title,
                    onClick = {
                        currentPlayingSong = if (currentPlayingSong?.title == song.title) null else song
                        viewModel.play(song) // ✅ Reproduce canción
                    }
                )
            }
        }
    }
}

@Composable
fun AlbumHeader(albumTitle: String) {
    val albumImageUrl = getAlbumImage(albumTitle)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(200.dp),
            color = Color.DarkGray
        ) {
            Image(
                painter = rememberAsyncImagePainter(albumImageUrl),
                contentDescription = albumTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = albumTitle,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Playlist • Spotify",
            color = Color.LightGray,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SongItem(
    song: Song,
    trackNumber: Int,
    isCurrentlyPlaying: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCurrentlyPlaying) {
                Icon(
                    Icons.Filled.Pause,
                    contentDescription = "Pausar",
                    tint = Color(0xFF1DB954),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = trackNumber.toString(),
                    color = Color.LightGray,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = if (isCurrentlyPlaying) Color(0xFF1DB954) else Color.White,
                fontSize = 16.sp,
                fontWeight = if (isCurrentlyPlaying) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                text = song.artist,
                color = Color.LightGray,
                fontSize = 14.sp
            )
        }

        Text(
            text = song.duration,
            color = Color.LightGray,
            fontSize = 14.sp
        )

    }
}

fun getSongsForAlbum(albumTitle: String): List<Song> {
    return when (albumTitle) {
        "Éxitos Electro" -> listOf(
            Song("Better Days", "Bensound", "2:37", false,
                "https://www.bensound.com/bensound-music/bensound-betterdays.mp3",
                "https://cdn.pixabay.com/photo/2015/08/19/23/49/concert-896786_1280.jpg"),
            Song("Delete", "Badt", "6:07", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                "https://cdn.pixabay.com/photo/2018/02/16/02/03/pocket-watch-3156771_1280.jpg"),
            Song("Breeze", "Bensound", "2:23", false,
                "https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3","https://cdn.pixabay.com/photo/2025/07/16/15/01/karlsbad-9718003_1280.jpg"),
            Song("Dreams", "Bensound", "3:45", false,
                "https://www.bensound.com/bensound-music/bensound-dreams.mp3","https://static.vecteezy.com/system/resources/thumbnails/009/273/280/small/concept-of-loneliness-and-disappointment-in-love-sad-man-sitting-element-of-the-picture-is-decorated-by-nasa-free-photo.jpg"),
            Song("Creative", "Danny", "2:43", false,
                "https://www.bensound.com/bensound-music/bensound-creativeminds.mp3","https://img.freepik.com/vector-gratis/vector-onda-azul-transparente_1055-7084.jpg?semt=ais_hybrid&w=740&q=80")
        )

        "Éxitos del Ayer" -> listOf(
            Song("Hace Mucho Tiempo", "Arcángel", "2:51", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                "https://cdn.pixabay.com/photo/2016/03/27/21/37/angel-1284369_1280.jpg"
            ),
            Song("Borro Cassette", "Maluma", "3:26", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                "https://cdn.pixabay.com/photo/2015/08/19/23/49/concert-896786_1280.jpg"
            ),
            Song("UN PESO", "J Balvin, Bad Bunny, Marciano Cantero", "4:36", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
                "https://cdn.pixabay.com/photo/2018/02/16/02/03/pocket-watch-3156771_1280.jpg"
            ),
            Song("Primera Cita", "Carín León", "3:06", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
                "https://cdn.pixabay.com/photo/2025/07/16/15/01/karlsbad-9718003_1280.jpg"
            ),
            Song("Sola (Remix)", "Anuel AA, Daddy Yankee, Zion & Lennox, Farruko, Wisin", "5:07", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
                "https://static.vecteezy.com/system/resources/thumbnails/009/273/280/small/concept-of-loneliness-and-disappointment-in-love-sad-man-sitting-element-of-the-picture-is-decorated-by-nasa-free-photo.jpg"
            )
        )

        "Viva Latino" -> listOf(
            Song("Culpable", "Junior H", "4:21", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                "https://static.vecteezy.com/system/resources/thumbnails/009/273/280/small/concept-of-loneliness-and-disappointment-in-love-sad-man-sitting-element-of-the-picture-is-decorated-by-nasa-free-photo.jpg"
            ),
            Song("Chula Vente", "Luis R Conriquez, Fuerza Regida, Neton Vega", "4:01", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
                "https://static.vecteezy.com/system/resources/thumbnails/009/273/280/small/concept-of-loneliness-and-disappointment-in-love-sad-man-sitting-element-of-the-picture-is-decorated-by-nasa-free-photo.jpg"
            ),
            Song("TU VAS SIN", "Rels B", "1:49", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
                "https://cdn.pixabay.com/photo/2025/07/16/15/01/karlsbad-9718003_1280.jpg"
            ),
            Song("TODO KE VER", "Jere Klein, Katteyes, Mateo on the Beatz", "2:37", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
                "https://cdn.pixabay.com/photo/2015/08/19/23/49/concert-896786_1280.jpg"
            ),
            Song("ESTA ES TU CASA NENA", "Kapo, Camilo", "3:28", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
                "https://cdn.pixabay.com/photo/2015/08/19/23/49/concert-896786_1280.jpg"
            )
        )
        "Top 50 - PERU" -> listOf(
            Song("No tiene Sentido", "Beéle", "2:37", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
                "https://img.freepik.com/vector-gratis/vector-onda-azul-transparente_1055-7084.jpg?semt=ais_hybrid&w=740&q=80"
            ),
            Song("La Plena - W Sound 05", "W Sound, Beéle, Ovy On The Drums", "2:29", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
                "https://cdn.pixabay.com/photo/2018/02/16/02/03/pocket-watch-3156771_1280.jpg"
            ),
            Song("Shiny", "Easykid", "2:38", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
                "https://static.vecteezy.com/system/resources/thumbnails/009/273/280/small/concept-of-loneliness-and-disappointment-in-love-sad-man-sitting-element-of-the-picture-is-decorated-by-nasa-free-photo.jpg"
            ),
            Song("si te pillara", "Beéle", "3:04", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
                "https://cdn.pixabay.com/photo/2018/02/16/02/03/pocket-watch-3156771_1280.jpg"
            ),
            Song("YO y TÚ", "Ovy On The Drums, Quevedo, Beéle", "3:17", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                "https://cdn.pixabay.com/photo/2025/07/16/15/01/karlsbad-9718003_1280.jpg"
            )
        )

        "Top 50 - GLOBAL" -> listOf(
            Song("Golden", "HUNTR/X, EJAE, AUDREY NUNA, REI AMI", "3:25", false,
                "https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3",
                "https://cdn.pixabay.com/photo/2018/02/16/02/03/pocket-watch-3156771_1280.jpg"
            ),
            Song("Back to friends", "sombr", "3:17", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                "https://cdn.pixabay.com/photo/2025/07/16/15/01/karlsbad-9718003_1280.jpg"
            ),
            Song("Ordinary", "Alex Warren", "3:06", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
                "https://cdn.pixabay.com/photo/2018/02/16/02/03/pocket-watch-3156771_1280.jpg"
            ),
            Song("Don't Say You Love Me", "Jin", "3:00", false,
                "https://www.bensound.com/bensound-music/bensound-betterdays.mp3",
                "https://cdn.pixabay.com/photo/2016/03/27/21/37/angel-1284369_1280.jpg"
            ),
            Song("Man I Need", "Olivia Dean", "3:03", false,
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                "https://cdn.pixabay.com/photo/2025/07/16/15/01/karlsbad-9718003_1280.jpg"
            )
        )


        else -> listOf(
            Song("Canción Ejemplo", "Artista Desconocido", "3:30")
        )
    }
}

fun getAlbumImage(albumTitle: String): String {
    return when (albumTitle) {
        "Éxitos Electro" -> "https://img.freepik.com/psd-gratis/disco-vinilo-clasico-atemporal-musica_632498-24357.jpg?semt=ais_hybrid&w=740&q=80"
        "Éxitos del Ayer" -> "https://t2.genius.com/unsafe/952x0/https%3A%2F%2Fimages.genius.com%2Fe7c9c4bb5e57dc888bfaada17162a1f6.1000x1000x1.png"
        "Viva Latino" -> "https://akamai.sscdn.co/uploadfile/letras/albuns/4/f/d/b/3493331751652321.jpg"
        "Top 50 - PERU" -> "https://charts-images.scdn.co/assets/locale_en/regional/weekly/region_pe_large.jpg"
        "Top 50 - GLOBAL" -> "https://charts-images.scdn.co/assets/locale_en/regional/weekly/region_global_large.jpg"
        else -> "https://i.scdn.co/image/ab67706f000000021e4ee7d63fd0c073fbcf0a5a"
    }
}
