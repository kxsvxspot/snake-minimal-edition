package com.snakeminimal.edition.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snakeminimal.edition.domain.ThemeOption
import com.snakeminimal.edition.ui.game.GameScreen
import com.snakeminimal.edition.ui.game.GameViewModel
import com.snakeminimal.edition.ui.menu.MenuScreen
import com.snakeminimal.edition.ui.theme.SnakeTheme

@Composable
fun SnakeApp(
    appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory),
    gameViewModel: GameViewModel = viewModel(factory = GameViewModel.Factory),
) {
    val userData by appViewModel.userData.collectAsStateWithLifecycle()

    SnakeTheme(userData?.theme ?: ThemeOption.DARK) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
        ) {
            val data = userData ?: return@Box
            if (gameViewModel.isPlaying) {
                GameScreen(
                    viewModel = gameViewModel,
                    controls = data.controls,
                    bestScore = data.progress.bestScore,
                    onControlsChange = appViewModel::setControls,
                    onExit = gameViewModel::quit,
                )
            } else {
                MenuScreen(
                    userData = data,
                    onPlay = { gameViewModel.start(data.progress.bestScore) },
                    onThemeChange = appViewModel::setTheme,
                    onControlsChange = appViewModel::setControls,
                )
            }
        }
    }
}
