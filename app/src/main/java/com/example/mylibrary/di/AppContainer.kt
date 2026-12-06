package com.example.mylibrary.di

import android.content.Context
import com.example.mylibrary.data.local.AppDatabase
import com.example.mylibrary.data.local.CoverStorage
import com.example.mylibrary.data.repository.AuthRepository
import com.example.mylibrary.data.repository.BookRepository
import com.example.mylibrary.data.repository.PreferencesSettingsRepository
import com.example.mylibrary.data.repository.RoomAuthRepository
import com.example.mylibrary.data.repository.RoomBookRepository
import com.example.mylibrary.data.repository.SettingsRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Contenedor de dependencias manual. Crea cada repositorio UNA sola vez
 * y se lo entrega a los ViewModels a través de [AppViewModelFactory].
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy { AppDatabase.build(appContext) }
    val coverStorage = CoverStorage(appContext)
    val settingsRepository: SettingsRepository = PreferencesSettingsRepository(appContext)
    val authRepository: AuthRepository by lazy { RoomAuthRepository(database.userDao(), settingsRepository) }

    /** Usuario con la sesión abierta (0 = sin sesión). */
    private val currentUserId = settingsRepository.settings.map { it.userId }.distinctUntilChanged()
    val bookRepository: BookRepository by lazy { RoomBookRepository(database.bookDao(), currentUserId, coverStorage) }

    val viewModelFactory = AppViewModelFactory(this)
}
