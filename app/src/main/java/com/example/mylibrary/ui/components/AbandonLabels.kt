package com.example.mylibrary.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.mylibrary.model.AbandonReasonLabels

/** Motivo de abandono en el idioma elegido (en la base se guarda en español). */
@Composable
fun abandonReasonLabel(reason: String): String =
    AbandonReasonLabels[reason]?.let { stringResource(it) } ?: reason
