package com.example.mylibrary.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Guarda las portadas elegidas de la galería dentro del almacenamiento privado de la app
 * (filesDir/portadas). En la base de datos solo se guarda la ruta del archivo.
 */
class CoverStorage(
    private val context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {
    private val dir: File get() = File(context.filesDir, "portadas")

    /** Copia la imagen elegida y devuelve la ruta del archivo, o null si falló. */
    suspend fun saveFromUri(uri: Uri): String? = withContext(io) {
        runCatching {
            dir.mkdirs()
            val target = File(dir, "${UUID.randomUUID()}.jpg")
            val input = context.contentResolver.openInputStream(uri)
            if (input == null) {
                null
            } else {
                input.use { source -> target.outputStream().use { out -> source.copyTo(out) } }
                target.absolutePath
            }
        }.getOrNull()
    }

    /** Borra una portada, solo si está dentro de la carpeta de portadas de la app. */
    suspend fun delete(path: String) {
        if (path.isBlank()) return
        withContext(io) { deleteNow(path) }
    }

    /** Versión no suspendida, para usarla cuando el ViewModel se destruye. */
    fun deleteNow(path: String) {
        if (path.isBlank()) return
        val file = File(path)
        if (file.parentFile == dir) runCatching { file.delete() }
    }
}
