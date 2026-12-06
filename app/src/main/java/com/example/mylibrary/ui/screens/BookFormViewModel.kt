package com.example.mylibrary.ui.screens

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylibrary.R
import com.example.mylibrary.data.local.CoverStorage
import com.example.mylibrary.data.repository.BookRepository
import com.example.mylibrary.model.AbandonReasons
import com.example.mylibrary.model.Book
import com.example.mylibrary.model.CoverColors
import com.example.mylibrary.model.Genres
import com.example.mylibrary.model.ReadingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Identificador que significa "libro nuevo". */
const val NEW_BOOK_ID = -1

data class BookFormUiState(
    val isEditing: Boolean = false,
    val title: String = "",
    val author: String = "",
    val genre: String = Genres.first(),
    val pages: String = "",
    val status: ReadingStatus = ReadingStatus.PENDIENTE,
    val synopsis: String = "",
    val currentPage: String = "",
    val abandonReason: String = AbandonReasons.first(),
    val coverPath: String = "",
    val showErrors: Boolean = false,
    val saved: Boolean = false
) {
    private val pagesValid: Boolean get() = (pages.toIntOrNull() ?: 0) > 0
    private val currentPageValid: Boolean get() =
        status != ReadingStatus.ABANDONADO || (currentPage.toIntOrNull() ?: 0) <= (pages.toIntOrNull() ?: 0)

    @get:StringRes val titleError: Int? get() = if (showErrors && title.isBlank()) R.string.error_required else null
    @get:StringRes val authorError: Int? get() = if (showErrors && author.isBlank()) R.string.error_required else null
    @get:StringRes val pagesError: Int? get() = if (showErrors && !pagesValid) R.string.error_invalid_number else null
    @get:StringRes val currentPageError: Int? get() =
        if (showErrors && !currentPageValid) R.string.error_page_exceeds else null
    val isValid: Boolean get() = title.isNotBlank() && author.isNotBlank() && pagesValid && currentPageValid
}

class BookFormViewModel(
    private val bookId: Int,
    private val repository: BookRepository,
    private val coverStorage: CoverStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookFormUiState(isEditing = bookId != NEW_BOOK_ID))
    val uiState: StateFlow<BookFormUiState> = _uiState.asStateFlow()

    private var existing: Book? = null

    /** Portada recién elegida que todavía no se guardó con el libro. */
    private var pendingCover: String? = null

    init {
        if (bookId != NEW_BOOK_ID) {
            viewModelScope.launch {
                repository.observeBook(bookId).first()?.let { book ->
                    existing = book
                    _uiState.update {
                        it.copy(
                            title = book.title,
                            author = book.author,
                            genre = book.genre,
                            pages = book.pages.toString(),
                            status = book.status,
                            synopsis = book.synopsis,
                            currentPage = if (book.currentPage > 0) book.currentPage.toString() else "",
                            abandonReason = book.abandonReason.ifBlank { AbandonReasons.first() },
                            coverPath = book.coverPath
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value) }
    fun onAuthorChange(value: String) = _uiState.update { it.copy(author = value) }
    fun onGenreChange(value: String) = _uiState.update { it.copy(genre = value) }
    fun onPagesChange(value: String) = _uiState.update { it.copy(pages = value.filter(Char::isDigit)) }
    fun onStatusChange(value: ReadingStatus) = _uiState.update { it.copy(status = value) }
    fun onSynopsisChange(value: String) = _uiState.update { it.copy(synopsis = value) }
    fun onCurrentPageChange(value: String) = _uiState.update { it.copy(currentPage = value.filter(Char::isDigit)) }
    fun onAbandonReasonChange(value: String) = _uiState.update { it.copy(abandonReason = value) }

    /** Copia la imagen elegida de la galería al almacenamiento de la app. */
    fun onCoverPicked(uri: Uri) {
        viewModelScope.launch {
            val path = coverStorage.saveFromUri(uri) ?: return@launch
            pendingCover?.let { coverStorage.delete(it) }
            pendingCover = path
            _uiState.update { it.copy(coverPath = path) }
        }
    }

    fun onCoverRemove() {
        pendingCover?.let { path -> viewModelScope.launch { coverStorage.delete(path) } }
        pendingCover = null
        _uiState.update { it.copy(coverPath = "") }
    }

    override fun onCleared() {
        // Si se sale del formulario sin guardar, no se deja la foto huérfana.
        if (!_uiState.value.saved) pendingCover?.let { coverStorage.deleteNow(it) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (!state.isValid) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        viewModelScope.launch {
            val base = existing
            repository.saveBook(
                Book(
                    id = base?.id ?: 0,
                    title = state.title.trim(),
                    author = state.author.trim(),
                    genre = state.genre,
                    pages = state.pages.toInt(),
                    status = state.status,
                    rating = base?.rating ?: 0,
                    favorite = base?.favorite ?: false,
                    synopsis = state.synopsis.trim(),
                    coverColor = base?.coverColor ?: CoverColors.random(),
                    currentPage = if (state.status == ReadingStatus.ABANDONADO) state.currentPage.toIntOrNull() ?: 0 else 0,
                    abandonReason = if (state.status == ReadingStatus.ABANDONADO) state.abandonReason else "",
                    coverPath = state.coverPath
                )
            )
            _uiState.update { it.copy(saved = true) }
        }
    }
}
