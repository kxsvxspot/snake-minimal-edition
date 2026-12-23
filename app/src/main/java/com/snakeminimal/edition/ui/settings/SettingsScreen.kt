package com.snakeminimal.edition.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snakeminimal.edition.R
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.GraphicsQuality
import com.snakeminimal.edition.domain.Language
import com.snakeminimal.edition.domain.ThemeOption
import com.snakeminimal.edition.domain.UserData
import com.snakeminimal.edition.ui.i18n.tr
import com.snakeminimal.edition.ui.menu.Selector
import com.snakeminimal.edition.ui.menu.controlLabel

@Composable
fun SettingsScreen(
    userData: UserData,
    language: Language,
    onThemeChange: (ThemeOption) -> Unit,
    onControlsChange: (ControlScheme) -> Unit,
    onLanguageChange: (Language) -> Unit,
    onQualityChange: (GraphicsQuality) -> Unit,
    onBack: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            TextButton(onClick = onBack) { Text("‹ " + tr(R.string.back)) }
            Text(
                tr(R.string.settings),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            Selector(
                title = tr(R.string.controls),
                options = ControlScheme.entries,
                selected = userData.controls,
                label = { controlLabel(it) },
                onSelect = onControlsChange,
            )
            Selector(
                title = tr(R.string.language),
                options = Language.entries,
                selected = language,
                label = {
                    tr(if (it == Language.SPANISH) R.string.language_es else R.string.language_en)
                },
                onSelect = onLanguageChange,
            )
            Selector(
                title = tr(R.string.graphics),
                options = GraphicsQuality.entries,
                selected = userData.quality,
                label = {
                    tr(
                        when (it) {
                            GraphicsQuality.LOW -> R.string.quality_low
                            GraphicsQuality.MEDIUM -> R.string.quality_medium
                            GraphicsQuality.HIGH -> R.string.quality_high
                        },
                    )
                },
                onSelect = onQualityChange,
            )
            Selector(
                title = tr(R.string.theme),
                options = ThemeOption.entries,
                selected = userData.theme,
                label = {
                    tr(
                        when (it) {
                            ThemeOption.LIGHT -> R.string.theme_light
                            ThemeOption.DARK -> R.string.theme_dark
                            ThemeOption.BURGUNDY -> R.string.theme_burgundy
                        },
                    )
                },
                onSelect = onThemeChange,
            )
        }
    }
}
