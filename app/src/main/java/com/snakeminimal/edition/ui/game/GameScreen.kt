package com.snakeminimal.edition.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snakeminimal.edition.R
import com.snakeminimal.edition.domain.ControlScheme
import com.snakeminimal.edition.domain.Direction
import com.snakeminimal.edition.domain.GameStatus
import com.snakeminimal.edition.ui.controls.ArrowPad
import com.snakeminimal.edition.ui.controls.Joystick
import com.snakeminimal.edition.ui.controls.swipeControls
import com.snakeminimal.edition.ui.i18n.tr
import com.snakeminimal.edition.ui.menu.Selector
import com.snakeminimal.edition.ui.menu.Stat
import com.snakeminimal.edition.ui.menu.controlLabel

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    controls: ControlScheme,
    bestScore: Int,
    look: SnakeLook,
    style: GraphicsStyle,
    onControlsChange: (ControlScheme) -> Unit,
    onExit: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val game = state.game

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.pause() }
    BackHandler {
        if (game.status == GameStatus.RUNNING) viewModel.pause() else onExit()
    }

    val swipeModifier = if (controls == ControlScheme.SWIPE) {
        Modifier.swipeControls(viewModel::turn)
    } else {
        Modifier
    }

    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().then(swipeModifier).padding(16.dp)) {
            val landscape = maxWidth > maxHeight
            val header: @Composable () -> Unit = {
                Header(game.score, maxOf(bestScore, game.score), game.level, state.coinsEarned, viewModel::pause)
            }
            if (landscape) {
                val panelWidth = min(maxWidth * 0.4f, 340.dp)
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        GameBoard(state, look, style, Modifier.aspectRatio(1f, matchHeightConstraintsFirst = true))
                    }
                    Column(
                        Modifier.width(panelWidth).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        header()
                        Controls(controls, viewModel::turn)
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    header()
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        GameBoard(state, look, style, Modifier.aspectRatio(1f))
                    }
                    Controls(controls, viewModel::turn)
                }
            }
        }

        when {
            game.status == GameStatus.PAUSED -> GameDialog(tr(R.string.paused)) {
                Selector(
                    title = tr(R.string.controls),
                    options = ControlScheme.entries,
                    selected = controls,
                    label = { controlLabel(it) },
                    onSelect = onControlsChange,
                )
                Button(viewModel::resume, Modifier.fillMaxWidth()) {
                    Text(tr(R.string.resume))
                }
                OutlinedButton(viewModel::restart, Modifier.fillMaxWidth()) {
                    Text(tr(R.string.restart))
                }
                TextButton(onExit) { Text(tr(R.string.menu)) }
            }

            game.isFinished -> GameDialog(
                tr(if (game.status == GameStatus.WON) R.string.you_win else R.string.game_over),
            ) {
                if (state.isNewRecord) {
                    Text(
                        tr(R.string.new_record),
                        color = MaterialTheme.colorScheme.tertiary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat(tr(R.string.score), game.score)
                    Stat(tr(R.string.level), game.level)
                }
                Text(
                    tr(R.string.reward, state.coinsEarned),
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(viewModel::restart, Modifier.fillMaxWidth()) {
                    Text(tr(R.string.play_again))
                }
                TextButton(onExit) { Text(tr(R.string.menu)) }
            }
        }
    }
}

@Composable
private fun Header(score: Int, best: Int, level: Int, coins: Int, onPause: () -> Unit) {
    val description = tr(R.string.pause)
    val color = MaterialTheme.colorScheme.onBackground
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Stat(tr(R.string.score), score)
        Stat(tr(R.string.level), level)
        Stat(tr(R.string.coins), coins)
        Stat(tr(R.string.best), best)
        IconButton(onClick = onPause, modifier = Modifier.semantics { contentDescription = description }) {
            Canvas(Modifier.size(18.dp)) {
                val bar = Size(size.width * 0.28f, size.height)
                drawRoundRect(color, Offset(size.width * 0.14f, 0f), bar, CornerRadius(bar.width / 2))
                drawRoundRect(color, Offset(size.width * 0.58f, 0f), bar, CornerRadius(bar.width / 2))
            }
        }
    }
}

@Composable
private fun Controls(controls: ControlScheme, onDirection: (Direction) -> Unit) {
    when (controls) {
        ControlScheme.JOYSTICK -> Joystick(onDirection)
        ControlScheme.ARROWS -> ArrowPad(onDirection)
        ControlScheme.SWIPE -> Text(
            text = tr(R.string.swipe_hint),
            modifier = Modifier.padding(vertical = 24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
