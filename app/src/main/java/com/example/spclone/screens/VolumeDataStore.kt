package com.example.spclone.storage

import android.content.Context
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// 📦 Extensión del contexto para acceder a DataStore
val Context.dataStore by preferencesDataStore(name = "settings")

object VolumePreferences {
    private val VOLUME_KEY = floatPreferencesKey("volume_level")

    // ✅ Guardar volumen
    suspend fun saveVolume(context: Context, volume: Float) {
        context.dataStore.edit { settings ->
            settings[VOLUME_KEY] = volume
        }
    }

    // ✅ Obtener volumen (con manejo de errores)
    fun getVolume(context: Context): Flow<Float> {
        return context.dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences()) // ⚠️ Evita que la app se caiga
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                preferences[VOLUME_KEY] ?: 1f // 1f por defecto si no existe
            }
    }
}
