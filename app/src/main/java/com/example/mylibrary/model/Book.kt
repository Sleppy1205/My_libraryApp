package com.example.mylibrary.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.mylibrary.R

enum class ReadingStatus(@param:StringRes val label: Int) {
    PENDIENTE(R.string.status_pending),
    LEYENDO(R.string.status_reading),
    TERMINADO(R.string.status_finished)
}

enum class SortOrder(@param:StringRes val label: Int) {
    TITULO(R.string.sort_title),
    AUTOR(R.string.sort_author),
    RECIENTES(R.string.sort_recent)
}

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val genre: String,
    val pages: Int,
    val status: ReadingStatus,
    val rating: Int = 0,
    val favorite: Boolean = false,
    val synopsis: String = "",
    val coverColor: Color
)

/** Géneros tal como se guardan en la base (clave estable, en español). */
val Genres = listOf("Novela", "Ciencia ficción", "Fantasía", "Historia", "Ensayo", "Poesía", "Otro")

/** Texto traducible de cada género de [Genres]. */
val GenreLabels: Map<String, Int> = mapOf(
    "Novela" to R.string.genre_novel,
    "Ciencia ficción" to R.string.genre_scifi,
    "Fantasía" to R.string.genre_fantasy,
    "Historia" to R.string.genre_history,
    "Ensayo" to R.string.genre_essay,
    "Poesía" to R.string.genre_poetry,
    "Otro" to R.string.genre_other
)

val CoverColors = listOf(
    Color(0xFF2D5130), Color(0xFFB5472F), Color(0xFFC9A227),
    Color(0xFF2F4B6B), Color(0xFF5B3A5E), Color(0xFF3F6B4A)
)
