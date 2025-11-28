package com.example.spclone.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.spclone.screens.*
import com.google.firebase.auth.FirebaseAuth
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
  val navController = rememberNavController()
  val playerViewModel: PlayerViewModel = viewModel()
  var isLoggedIn by remember {
    mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
  }

  NavHost(
    navController = navController,
    startDestination = if (isLoggedIn) "home" else "login",
    modifier = modifier
  ) {
    composable("login") {
      LoginScreen(
        onLoginSuccess = {
          isLoggedIn = true
          navController.navigate("home") {
            popUpTo("login") { inclusive = true }
          }
        },
        onNavigateToRegister = {
          navController.navigate("register")
        }
      )
    }

    composable("register") {
      RegisterScreen(
        onRegisterSuccess = {
          isLoggedIn = true
          navController.navigate("home") {
            popUpTo(0)
            launchSingleTop = true
          }
        },
        onNavigateToLogin = {
          navController.navigate("login") {
            popUpTo("register") { inclusive = true }
            launchSingleTop = true
          }
        }
      )
    }

    composable("home") {
      HomeScreen(
        onLogout = {
          FirebaseAuth.getInstance().signOut()
          isLoggedIn = false
          navController.navigate("login") {
            popUpTo("home") { inclusive = true }
          }
        },
        onAlbumClick = { albumTitle ->
          val encodedTitle = URLEncoder.encode(albumTitle, StandardCharsets.UTF_8.toString())
          navController.navigate("album/$encodedTitle")
        },
        onNavigateToUser = { navController.navigate("user") },
        onNavigateToBuscar = { navController.navigate("buscar") },
        onNavigateToBiblioteca = { navController.navigate("biblioteca") },
        onCrearClick = { navController.navigate("crear_Playlist") },
        playerViewModel = playerViewModel,
        onOpenPlayer = { navController.navigate("player") }
      )
    }

    composable("user") {
      UserScreen(
        onBack = { navController.popBackStack() },
        onNavigateToAddFriends = {
          navController.navigate("add_friends")
        }
      )
    }

    composable("add_friends") {
      AddFriendsScreen(
        onBack = { navController.popBackStack() },
        playerViewModel = playerViewModel,
        onNavigateToUserPlaylists = { uid, email ->
          val encodedEmail = URLEncoder.encode(email, StandardCharsets.UTF_8.toString())
          navController.navigate("user_playlists/$uid/$encodedEmail")
        }
      )
    }

    composable(
      "user_playlists/{uid}/{email}",
      arguments = listOf(
        navArgument("uid") { type = NavType.StringType },
        navArgument("email") { type = NavType.StringType }
      )
    ) { backStackEntry ->
      val uid = backStackEntry.arguments?.getString("uid") ?: ""
      val emailEncoded = backStackEntry.arguments?.getString("email") ?: ""
      val email = URLDecoder.decode(emailEncoded, StandardCharsets.UTF_8.toString())

      UserPlaylistsScreen(
        userId = uid,
        userEmail = email,
        onBack = { navController.popBackStack() }
      )
    }

    composable(
      route = "album/{albumTitle}",
      arguments = listOf(navArgument("albumTitle") { type = NavType.StringType })
    ) { backStackEntry ->
      val encodedTitle = backStackEntry.arguments?.getString("albumTitle") ?: ""
      val albumTitle = URLDecoder.decode(encodedTitle, StandardCharsets.UTF_8.toString())

      AlbumScreen(
        albumTitle = albumTitle,
        onBackClick = { navController.popBackStack() },
        viewModel = playerViewModel,
        onExpandMiniPlayer = { navController.navigate("player") }
      )
    }

    composable("buscar") {
      BuscarScreen(
        viewModel = playerViewModel,
        onBack = { navController.popBackStack() },
        onExpandPlayer = { navController.navigate("player") } // 🔁 Para abrir reproductor
      )
    }

    composable("crear_Playlist") {
      CrearPlaylistScreen(
        navController = navController,
        onBack = { navController.popBackStack(); true }
      )
    }

    composable(
      route = "editar_playlist/{playlistId}/{playlistName}/{albumTitle}",
      arguments = listOf(
        navArgument("playlistId") { type = NavType.StringType },
        navArgument("playlistName") { type = NavType.StringType },
        navArgument("albumTitle") { type = NavType.StringType }
      )
    ) { backStackEntry ->
      val playlistId = backStackEntry.arguments?.getString("playlistId") ?: ""
      val playlistNameEncoded = backStackEntry.arguments?.getString("playlistName") ?: ""
      val albumTitleEncoded = backStackEntry.arguments?.getString("albumTitle") ?: ""

      val playlistName = URLDecoder.decode(playlistNameEncoded, StandardCharsets.UTF_8.toString())
      val albumTitle = URLDecoder.decode(albumTitleEncoded, StandardCharsets.UTF_8.toString())

      EditarPlaylistScreen(
        playlistId = playlistId,
        playlistName = playlistName,
        albumTitle = albumTitle,
        navController = navController,
        playerViewModel = playerViewModel,
        onExpandPlayer = { navController.navigate("player") } // ✅
      )
    }

    composable("biblioteca") {
      BibliotecaScreen(
        navController = navController,
        onBack = { navController.popBackStack() }
      )
    }

    composable("player") {
      FullPlayerScreen(
        viewModel = playerViewModel,
        onBack = { navController.popBackStack() }
      )
    }
  }
}
