package com.example.mylibrary.ui.screens

/** Forma usuario@dominio.ext, por ejemplo ana@gmail.com. */
private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

internal fun isValidEmail(value: String): Boolean = EMAIL_REGEX.matches(value.trim())
