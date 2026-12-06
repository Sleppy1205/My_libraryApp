package com.example.mylibrary

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mylibrary.navigation.AppNavigation
import com.example.mylibrary.ui.screens.SettingsViewModel
import com.example.mylibrary.ui.theme.MyLibraryTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = (application as MyLibraryApplication).container.viewModelFactory
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory.settings)
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()

            LocalizedContent(language = settings.language) {
                MyLibraryTheme(darkTheme = settings.darkTheme) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        AppNavigation(factory = factory)
                    }
                }
            }
        }
    }
}

/**
 * Aplica a toda la UI el idioma elegido en Ajustes ("English" o "Español").
 * Crea una Configuration con ese Locale y se la entrega a Compose junto con sus recursos,
 * de modo que stringResource() lee res/values-en o res/values según corresponda.
 */
@Composable
private fun LocalizedContent(language: String, content: @Composable () -> Unit) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val locale = remember(language) { Locale.forLanguageTag(if (language == "English") "en" else "es") }
    val configuration = remember(baseConfiguration, locale) {
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }
    val context = remember(baseContext, configuration) {
        LocalizedContext(baseContext, baseContext.createConfigurationContext(configuration).resources)
    }
    CompositionLocalProvider(
        LocalContext provides context,
        LocalConfiguration provides configuration,
        LocalResources provides context.resources,
        content = content
    )
}

/**
 * Envuelve el contexto de la Activity (para que Navigation, ViewModels y demás la sigan encontrando)
 * pero devuelve los recursos del idioma elegido.
 */
private class LocalizedContext(base: Context, private val localizedResources: Resources) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}
