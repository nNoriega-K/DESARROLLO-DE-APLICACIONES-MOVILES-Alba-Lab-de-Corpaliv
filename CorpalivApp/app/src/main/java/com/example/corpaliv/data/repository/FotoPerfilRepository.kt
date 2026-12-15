package com.example.corpaliv.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import java.io.File

// Guarda y carga la foto de perfil en el almacenamiento interno de la app.
class FotoPerfilRepository(context: Context) {

    private companion object {
        const val CARPETA_CAMARA = "camera"
    }

    private val appContext = context.applicationContext
    private val archivo = File(appContext.filesDir, "foto_perfil.jpg")

    // Devuelve la foto guardada, o null si todavia no hay ninguna
    fun cargar(): ImageBitmap? = if (archivo.exists()) decodificar(archivo) else null

    // Copia la imagen elegida en la galeria a la carpeta privada de la app
    fun guardar(uri: Uri): ImageBitmap? {
        return try {
            val entrada = appContext.contentResolver.openInputStream(uri) ?: return null
            entrada.use { origen ->
                archivo.outputStream().use { destino -> origen.copyTo(destino) }
            }
            decodificar(archivo)
        } catch (e: Exception) {
            null
        }
    }

    // Crea un archivo temporal y devuelve su direccion segura (FileProvider).
    // La app de camara guarda ahi la foto; despues se copia con guardar().
    fun crearUriCamara(): Uri {
        val carpeta = File(appContext.cacheDir, CARPETA_CAMARA)
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw IllegalStateException("No se pudo crear la carpeta de la cámara")
        }
        val temporal = File.createTempFile("perfil_", ".jpg", carpeta)
        return FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            temporal
        )
    }

    // Borra las fotos temporales de la camara (ya no se necesitan despues de guardar)
    fun limpiarTemporales() {
        File(appContext.cacheDir, CARPETA_CAMARA).listFiles()?.forEach { it.delete() }
    }

    // Reduce la imagen (las fotos de camara son enormes) y corrige la rotacion
    private fun decodificar(archivo: File): ImageBitmap? {
        return try {
            val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(archivo.path, medidas)

            var reduccion = 1
            while (medidas.outWidth / reduccion > 600 || medidas.outHeight / reduccion > 600) {
                reduccion *= 2
            }
            val opciones = BitmapFactory.Options().apply { inSampleSize = reduccion }
            val bitmap = BitmapFactory.decodeFile(archivo.path, opciones) ?: return null

            val grados = when (
                ExifInterface(archivo.path).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val resultado = if (grados != 0f) {
                val matriz = Matrix().apply { postRotate(grados) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
            } else {
                bitmap
            }
            resultado.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
}
