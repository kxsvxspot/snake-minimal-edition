package com.snakeminimal.edition.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.snakeminimal.edition.domain.ThemeOption
import com.snakeminimal.edition.domain.UserData
import com.snakeminimal.edition.ui.game.GameScreen
import com.snakeminimal.edition.ui.game.GameViewModel
import com.snakeminimal.edition.ui.game.GraphicsStyle
import com.snakeminimal.edition.ui.game.SnakeLook
import com.snakeminimal.edition.ui.i18n.ProvideLanguage
import com.snakeminimal.edition.ui.i18n.systemLanguage
import com.snakeminimal.edition.ui.menu.MenuScreen
import com.snakeminimal.edition.ui.settings.SettingsScreen
import com.snakeminimal.edition.ui.shop.ShopScreen
import com.snakeminimal.edition.ui.theme.SnakeTheme

private enum class Screen { MENU, SHOP, SETTINGS, GAME }

@Composable
fun SnakeApp(
    appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory),
    gameViewModel: GameViewModel = viewModel(factory = GameViewModel.Factory),
) {
    val userData by appViewModel.userData.collectAsStateWithLifecycle()
    var menuScreen by rememberSaveable { mutableStateOf(Screen.MENU) }

    SnakeTheme(userData?.theme ?: ThemeOption.DARK) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding(),
        ) {
            val data = userData ?: return@Box
            val screen = if (gameViewModel.isPlaying) Screen.GAME else menuScreen
            val style = GraphicsStyle.of(data.quality)

            ProvideLanguage(data.language ?: systemLanguage()) {
                Crossfade(
                    targetState = screen,
                    animationSpec = if (style.transitions) tween(280) else snap(),
                    label = "screen",
                ) { target ->
                    ScreenContent(
                        screen = target,
                        data = data,
                        style = style,
                        appViewModel = appViewModel,
                        gameViewModel = gameViewModel,
                        navigate = { menuScreen = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenContent(
    screen: Screen,
    data: UserData,
    style: GraphicsStyle,
    appViewModel: AppViewModel,
    gameViewModel: GameViewModel,
    navigate: (Screen) -> Unit,
) {
    val account = data.account
    val toMenu = { navigate(Screen.MENU) }
    if (screen == Screen.SHOP || screen == Screen.SETTINGS) BackHandler(onBack = toMenu)

    when (screen) {
        Screen.GAME -> GameScreen(
            viewModel = gameViewModel,
            controls = data.controls,
            bestScore = account.progress.bestScore,
            look = SnakeLook.of(account),
            style = style,
            onControlsChange = appViewModel::setControls,
            onExit = gameViewModel::quit,
        )
        Screen.SHOP -> ShopScreen(
            account = account,
            style = style,
            onPurchase = appViewModel::purchase,
            onEquip = appViewModel::equip,
            onUnequip = appViewModel::unequip,
            onBack = toMenu,
        )
        Screen.SETTINGS -> SettingsScreen(
            userData = data,
            language = data.language ?: systemLanguage(),
            onThemeChange = appViewModel::setTheme,
            onControlsChange = appViewModel::setControls,
            onLanguageChange = appViewModel::setLanguage,
            onQualityChange = appViewModel::setQuality,
            onBack = toMenu,
        )
        Screen.MENU -> MenuScreen(
            userData = data,
            onPlay = { gameViewModel.start(account.progress.bestScore) },
            onShop = { navigate(Screen.SHOP) },
            onSettings = { navigate(Screen.SETTINGS) },
        )
    }
}
