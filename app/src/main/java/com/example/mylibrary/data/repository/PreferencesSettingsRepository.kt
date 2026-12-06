package com.example.mylibrary.data.repository

import android.content.Context
import com.example.mylibrary.model.AppSettings
import com.example.mylibrary.model.SortOrder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Preferencias y sesión guardadas en el dispositivo (SharedPreferences).
 *
 * - El estado se expone como [StateFlow], igual que antes: las pantallas no saben dónde se guarda.
 * - La lectura inicial y cada escritura se hacen en Dispatchers.IO (main-safety).
 * - No se guardan contraseñas ni claves: solo tema, orden, idioma e id, nombre y correo de la sesión.
 */
class PreferencesSettingsRepository(
    context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : SettingsRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private val state = MutableStateFlow(AppSettings())
    override val settings: StateFlow<AppSettings> = state.asStateFlow()

    init {
        // Se leen las preferencias fuera del hilo principal.
        CoroutineScope(SupervisorJob() + io).launch {
            state.value = readFromDisk()
        }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        state.update { it.copy(darkTheme = enabled) }
        persist()
    }

    override suspend fun setSortOrder(order: SortOrder) {
        state.update { it.copy(sortOrder = order) }
        persist()
    }

    override suspend fun setLanguage(language: String) {
        state.update { it.copy(language = language) }
        persist()
    }

    override suspend fun setSession(userId: Int, name: String, email: String) {
        state.update { it.copy(userId = userId, userName = name, userEmail = email) }
        persist()
    }

    override suspend fun clearSession() {
        state.update { it.copy(userId = 0, userName = "", userEmail = "") }
        persist()
    }

    private suspend fun persist() {
        val current = state.value
        withContext(io) {
            prefs.edit()
                .putBoolean(KEY_DARK, current.darkTheme)
                .putString(KEY_SORT, current.sortOrder.name)
                .putString(KEY_LANGUAGE, current.language)
                .putInt(KEY_USER_ID, current.userId)
                .putString(KEY_NAME, current.userName)
                .putString(KEY_EMAIL, current.userEmail)
                .apply()
        }
    }

    private fun readFromDisk(): AppSettings {
        val defaults = AppSettings()
        val savedSort = prefs.getString(KEY_SORT, null)
        return AppSettings(
            darkTheme = prefs.getBoolean(KEY_DARK, defaults.darkTheme),
            sortOrder = SortOrder.entries.firstOrNull { it.name == savedSort } ?: defaults.sortOrder,
            language = prefs.getString(KEY_LANGUAGE, defaults.language) ?: defaults.language,
            userId = prefs.getInt(KEY_USER_ID, defaults.userId),
            userName = prefs.getString(KEY_NAME, defaults.userName) ?: defaults.userName,
            userEmail = prefs.getString(KEY_EMAIL, defaults.userEmail) ?: defaults.userEmail
        )
    }

    private companion object {
        const val FILE_NAME = "mylibrary_settings"
        const val KEY_DARK = "dark_theme"
        const val KEY_SORT = "sort_order"
        const val KEY_LANGUAGE = "language"
        const val KEY_USER_ID = "user_id"
        const val KEY_NAME = "user_name"
        const val KEY_EMAIL = "user_email"
    }
}
