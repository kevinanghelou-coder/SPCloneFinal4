package com.example.spclone.screens

// --- IMPORTS ---
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Modelo de usuario simplificado para búsqueda
data class UserEntry(
  val uid: String = "",        // ID del usuario (Firestore document ID)
  val email: String = ""       // Email del usuario
)

// ViewModel para manejar búsqueda de amigos y seguimiento
class FriendViewModel : ViewModel() {

  // Referencias a Firebase
  private val firestore = FirebaseFirestore.getInstance()
  private val auth = FirebaseAuth.getInstance()

  // Lista reactiva de usuarios encontrados
  private val _users = MutableStateFlow<List<UserEntry>>(emptyList())
  val users: StateFlow<List<UserEntry>> = _users

  /**
   * 🔍 Busca usuarios en Firestore que coincidan con el query por email
   * No incluye al usuario actual en los resultados.
   */
  fun searchUsers(query: String) {
    val currentUserUid = auth.currentUser?.uid ?: return

    // Si el campo está vacío, se limpia la lista
    if (query.isBlank()) {
      _users.value = emptyList()
      return
    }

    // Obtener todos los usuarios de Firestore
    firestore.collection("users")
      .get()
      .addOnSuccessListener { snapshot ->
        val matched = snapshot.documents.mapNotNull { doc ->
          val email = doc.getString("email") ?: return@mapNotNull null
          val uid = doc.id

          // Filtra resultados: ignora el usuario actual y hace búsqueda parcial
          if (uid != currentUserUid && email.contains(query, ignoreCase = true)) {
            UserEntry(uid, email)
          } else null
        }

        // Actualiza el flujo con los resultados encontrados
        _users.value = matched
      }
      .addOnFailureListener {
        println("❌ Error al buscar usuarios: ${it.message}")
        _users.value = emptyList()
      }
  }

  /**
   * 🔁 Limpia los resultados de búsqueda
   */
  fun clearResults() {
    _users.value = emptyList()
  }

  /**
   * 🤝 Seguir a otro usuario
   * Agrega el `targetUid` a la lista de `following` del usuario actual,
   * y viceversa: agrega el usuario actual a `followers` del otro usuario.
   */
  fun followUser(targetUid: String) {
    val currentUserUid = auth.currentUser?.uid ?: return

    val userRef = firestore.collection("users").document(currentUserUid)
    val targetRef = firestore.collection("users").document(targetUid)

    // Actualiza ambas listas usando una operación atómica (batch)
    firestore.runBatch { batch ->
      batch.update(
        userRef,
        "following",
        com.google.firebase.firestore.FieldValue.arrayUnion(targetUid)
      )
      batch.update(
        targetRef,
        "followers",
        com.google.firebase.firestore.FieldValue.arrayUnion(currentUserUid)
      )
    }.addOnSuccessListener {
      println("✅ Siguiendo al usuario $targetUid")
    }.addOnFailureListener {
      println("❌ Error al seguir usuario: ${it.message}")
    }
  }
}
