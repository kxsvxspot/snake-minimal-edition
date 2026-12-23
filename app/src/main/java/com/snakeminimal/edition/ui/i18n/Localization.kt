package com.snakeminimal.edition.ui.i18n

import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.snakeminimal.edition.domain.Language
import java.util.Locale

private val LocalLocalizedResources = staticCompositionLocalOf<Resources> {
    error("Falta ProvideLanguage")
}

/** Idioma del sistema si es español; inglés en cualquier otro caso. */
fun systemLanguage(): Language =
    if (Locale.getDefault().language == "es") Language.SPANISH else Language.ENGLISH

/** Carga los recursos en el idioma elegido sin reiniciar la actividad. */
@Composable
fun ProvideLanguage(language: Language, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val resources = remember(language, configuration, context) {
        val localized = Configuration(configuration)
        localized.setLocale(Locale.forLanguageTag(language.tag))
        context.createConfigurationContext(localized).resources
    }
    CompositionLocalProvider(LocalLocalizedResources provides resources, content = content)
}

@Composable
@ReadOnlyComposable
fun tr(@StringRes id: Int): String = LocalLocalizedResources.current.getString(id)

@Composable
@ReadOnlyComposable
fun tr(@StringRes id: Int, vararg args: Any): String =
    LocalLocalizedResources.current.getString(id, *args)
