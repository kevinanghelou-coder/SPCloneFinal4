package com.example.spclone.screens

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext



suspend fun getDominantColorFromUrl(context: Context, imageUrl: String): Color {
  return withContext(Dispatchers.IO) {
    try {
      val loader = ImageLoader(context)
      val request = ImageRequest.Builder(context)
        .data(imageUrl)
        .allowHardware(false) // Necesario para usar Palette
        .build()

      val result = (loader.execute(request) as SuccessResult).drawable
      val bitmap = (result as BitmapDrawable).bitmap

      val palette = Palette.from(bitmap).generate()
      val dominantColor = palette.getDominantColor(0xFF1C1C1C.toInt())

      Color(dominantColor)
    } catch (e: Exception) {
      Color(0xFF1C1C1C)
    }
  }
}
