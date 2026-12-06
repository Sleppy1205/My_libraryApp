package com.example.mylibrary.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mylibrary.R
import com.example.mylibrary.model.AbandonReasons
import com.example.mylibrary.model.Genres
import com.example.mylibrary.model.ReadingStatus
import com.example.mylibrary.ui.components.AppTopBar
import com.example.mylibrary.ui.components.DropdownField
import com.example.mylibrary.ui.components.FormField
import com.example.mylibrary.ui.components.ScreenContainer
import com.example.mylibrary.ui.components.abandonReasonLabel
import com.example.mylibrary.ui.components.genreLabel
import com.example.mylibrary.ui.components.rememberCoverBitmap

/** Sirve para agregar un libro nuevo y para editar uno existente. */
@Composable
fun BookFormRoute(
    factory: ViewModelProvider.Factory,
    onBack: () -> Unit
) {
    val viewModel: BookFormViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }

    BookFormScreen(
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onAuthorChange = viewModel::onAuthorChange,
        onGenreChange = viewModel::onGenreChange,
        onPagesChange = viewModel::onPagesChange,
        onStatusChange = viewModel::onStatusChange,
        onSynopsisChange = viewModel::onSynopsisChange,
        onCurrentPageChange = viewModel::onCurrentPageChange,
        onAbandonReasonChange = viewModel::onAbandonReasonChange,
        onCoverPicked = viewModel::onCoverPicked,
        onCoverRemove = viewModel::onCoverRemove,
        onSaveClick = viewModel::onSaveClick,
        onBack = onBack
    )
}

@Composable
fun BookFormScreen(
    state: BookFormUiState,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onGenreChange: (String) -> Unit,
    onPagesChange: (String) -> Unit,
    onStatusChange: (ReadingStatus) -> Unit,
    onSynopsisChange: (String) -> Unit,
    onCurrentPageChange: (String) -> Unit,
    onAbandonReasonChange: (String) -> Unit,
    onCoverPicked: (Uri) -> Unit,
    onCoverRemove: () -> Unit,
    onSaveClick: () -> Unit,
    onBack: () -> Unit
) {
    val statusLabels = ReadingStatus.entries.associateWith { stringResource(it.label) }
    val genreLabels = Genres.associateWith { genreLabel(it) }
    val reasonLabels = AbandonReasons.associateWith { abandonReasonLabel(it) }
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(if (state.isEditing) R.string.form_title_edit else R.string.form_title_add),
                onBack = onBack
            )
        }
    ) { inner ->
        ScreenContainer(Modifier.padding(inner)) {
            CoverPicker(coverPath = state.coverPath, onPicked = onCoverPicked, onRemove = onCoverRemove)
            FormField(
                state.title, onTitleChange, stringResource(R.string.field_title),
                error = state.titleError?.let { stringResource(it) }
            )
            FormField(
                state.author, onAuthorChange, stringResource(R.string.field_author),
                error = state.authorError?.let { stringResource(it) }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                    label = stringResource(R.string.field_genre),
                    value = genreLabels[state.genre] ?: state.genre,
                    options = genreLabels.values.toList(),
                    onSelect = { sel -> onGenreChange(genreLabels.entries.first { it.value == sel }.key) },
                    modifier = Modifier.weight(1f)
                )
                FormField(
                    state.pages, onPagesChange, stringResource(R.string.field_pages),
                    modifier = Modifier.weight(1f),
                    error = state.pagesError?.let { stringResource(it) },
                    keyboardType = KeyboardType.Number
                )
            }
            DropdownField(
                label = stringResource(R.string.field_reading_status),
                value = statusLabels.getValue(state.status),
                options = statusLabels.values.toList(),
                onSelect = { sel -> onStatusChange(statusLabels.entries.first { it.value == sel }.key) },
                modifier = Modifier.fillMaxWidth()
            )
            if (state.status == ReadingStatus.ABANDONADO) {
                Spacer(Modifier.height(8.dp))
                FormField(
                    state.currentPage, onCurrentPageChange, stringResource(R.string.field_current_page),
                    error = state.currentPageError?.let { stringResource(it) },
                    keyboardType = KeyboardType.Number
                )
                DropdownField(
                    label = stringResource(R.string.field_abandon_reason),
                    value = reasonLabels[state.abandonReason] ?: state.abandonReason,
                    options = reasonLabels.values.toList(),
                    onSelect = { sel -> onAbandonReasonChange(reasonLabels.entries.first { it.value == sel }.key) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(8.dp))
            FormField(
                state.synopsis, onSynopsisChange, stringResource(R.string.field_synopsis_optional),
                singleLine = false, minLines = 3
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onSaveClick, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.form_save)) }
        }
    }
}

/** Vista previa de la portada y botones para elegirla de la galería o quitarla. */
@Composable
private fun CoverPicker(
    coverPath: String,
    onPicked: (Uri) -> Unit,
    onRemove: () -> Unit
) {
    // Selector de fotos del sistema: no necesita permisos.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPicked(uri)
    }
    val preview = rememberCoverBitmap(coverPath)
    if (preview != null) {
        Image(
            bitmap = preview,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(120.dp)
                .aspectRatio(0.68f)
                .clip(MaterialTheme.shapes.small)
        )
        Spacer(Modifier.height(8.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) {
            Text(stringResource(if (coverPath.isBlank()) R.string.cover_choose else R.string.cover_change))
        }
        if (coverPath.isNotBlank()) {
            TextButton(onClick = onRemove) { Text(stringResource(R.string.cover_remove)) }
        }
    }
    Spacer(Modifier.height(12.dp))
}
