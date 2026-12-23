package com.snakeminimal.edition.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snakeminimal.edition.R
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.ThemeOption
import com.snakeminimal.edition.domain.UserData

@Composable
fun MenuScreen(
    userData: UserData,
    onPlay: () -> Unit,
    onThemeChange: (ThemeOption) -> Unit,
    onControlsChange: (ControlScheme) -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 14.sp,
                )
                Text(
                    text = stringResource(R.string.subtitle),
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 5.sp,
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat(stringResource(R.string.best), userData.progress.bestScore)
                Stat(stringResource(R.string.max_level), userData.progress.bestLevel)
                Stat(stringResource(R.string.games), userData.progress.gamesPlayed)
            }

            Spacer(Modifier.height(4.dp))

            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.play), style = MaterialTheme.typography.titleMedium)
            }

            Selector(
                title = stringResource(R.string.theme),
                options = ThemeOption.entries,
                selected = userData.theme,
                label = { themeLabel(it) },
                onSelect = onThemeChange,
            )
            Selector(
                title = stringResource(R.string.controls),
                options = ControlScheme.entries,
                selected = userData.controls,
                label = { controlLabel(it) },
                onSelect = onControlsChange,
            )
        }
    }
}

@Composable
fun Stat(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = label.uppercase(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun themeLabel(theme: ThemeOption): String = stringResource(
    when (theme) {
        ThemeOption.LIGHT -> R.string.theme_light
        ThemeOption.DARK -> R.string.theme_dark
        ThemeOption.BURGUNDY -> R.string.theme_burgundy
    },
)

@Composable
fun controlLabel(controls: ControlScheme): String = stringResource(
    when (controls) {
        ControlScheme.JOYSTICK -> R.string.control_joystick
        ControlScheme.ARROWS -> R.string.control_arrows
        ControlScheme.SWIPE -> R.string.control_swipe
    },
)
