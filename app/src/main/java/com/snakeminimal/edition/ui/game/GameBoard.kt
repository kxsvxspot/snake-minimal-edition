package com.snakeminimal.edition.ui.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.snakeminimal.edition.domain.Cell
import com.snakeminimal.edition.domain.Difficulty
import com.snakeminimal.edition.domain.GameStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val EFFECT_MS = 450f

@Composable
fun GameBoard(
    ui: GameUiState,
    look: SnakeLook,
    style: GraphicsStyle,
    modifier: Modifier = Modifier,
) {
    val state = ui.game
    val colors = MaterialTheme.colorScheme
    val running = state.status == GameStatus.RUNNING

    // Avance entre dos pasos del motor. Solo se lee al dibujar: no recompone.
    val progress = remember(ui.tick) { mutableFloatStateOf(if (running) 0f else 1f) }
    LaunchedEffect(ui.tick, running) {
        if (!running) {
            progress.floatValue = 1f
            return@LaunchedEffect
        }
        val duration = Difficulty.tickMillis(state.level) * 1_000_000f
        val start = withFrameNanos { it }
        while (progress.floatValue < 1f) {
            withFrameNanos { progress.floatValue = ((it - start) / duration).coerceAtMost(1f) }
        }
    }

    // Efecto al comer (anillo o partículas).
    var eatenAt by remember { mutableStateOf<Cell?>(null) }
    var effect by remember { mutableFloatStateOf(1f) }
    var seenFood by remember { mutableStateOf(state.foodEaten) }
    LaunchedEffect(state.foodEaten) {
        val ate = state.foodEaten > seenFood
        seenFood = state.foodEaten
        if (!ate || !style.hasEffects) {
            effect = 1f
            return@LaunchedEffect
        }
        eatenAt = state.snake.first()
        effect = 0f
        val start = withFrameNanos { it }
        while (effect < 1f) {
            withFrameNanos { effect = ((it - start) / (EFFECT_MS * 1_000_000f)).coerceAtMost(1f) }
        }
    }

    val pulse = foodPulse(enabled = style.foodPulse && running)

    Canvas(modifier) {
        val cell = size.minDimension / state.boardSize
        val t = progress.floatValue
        val corner = CornerRadius(cell * 0.6f)

        if (style.glow) {
            drawRoundRect(
                brush = Brush.radialGradient(
                    listOf(
                        colors.tertiary.copy(alpha = 0.16f).compositeOn(colors.surfaceVariant),
                        colors.surfaceVariant,
                    ),
                ),
                cornerRadius = corner,
            )
            drawRoundRect(
                color = colors.tertiary.copy(alpha = 0.45f),
                cornerRadius = corner,
                style = Stroke(cell * 0.08f),
            )
        } else {
            drawRoundRect(color = colors.surfaceVariant, cornerRadius = corner)
        }

        fun center(c: Cell) = Offset((c.x + 0.5f) * cell, (c.y + 0.5f) * cell)

        // La comida sigue visible hasta que la cabeza casi llega a ella.
        val ate = ui.previousFood != state.food
        val food = if (ate && t < 0.7f) ui.previousFood else state.food
        food?.let {
            val at = center(it)
            val radius = cell * 0.32f * (1f + 0.12f * pulse.value)
            if (style.glow) {
                drawCircle(colors.tertiary.copy(alpha = 0.18f), radius * 2.1f, at)
                drawCircle(colors.tertiary.copy(alpha = 0.22f), radius * 1.5f, at)
            }
            if (style.shadows) {
                drawCircle(Color.Black.copy(alpha = 0.22f), radius, at + Offset(cell * 0.1f, cell * 0.12f))
            }
            drawCircle(colors.tertiary, radius, at)
            if (style.highlights) {
                drawCircle(Color.White.copy(alpha = 0.6f), radius * 0.25f, at - Offset(radius, radius) * 0.32f)
            }
        }

        val previous = if (running) ui.previousSnake else state.snake
        val points = SnakeGeometry.smooth(SnakeGeometry.trail(previous, state.snake, t))
        val fallback = Vec(state.direction.dx.toFloat(), state.direction.dy.toFloat())
        drawSnake(points, SnakeGeometry.heading(points, fallback), cell, look, colors.primary, style)

        val burst = eatenAt
        if (burst != null && effect < 1f) {
            val at = center(burst)
            val fade = 1f - effect
            if (style.eatRing) {
                drawCircle(
                    colors.tertiary.copy(alpha = 0.6f * fade),
                    radius = cell * (0.4f + 1.1f * effect),
                    center = at,
                    style = Stroke(cell * 0.1f),
                )
            }
            for (i in 0 until style.particleCount) {
                val angle = 2f * PI.toFloat() * i / style.particleCount
                val distance = cell * effect * (if (i % 2 == 0) 2.4f else 1.6f)
                drawCircle(
                    color = (if (i % 3 == 0) colors.primary else colors.tertiary).copy(alpha = fade),
                    radius = cell * 0.13f * fade,
                    center = at + Offset(cos(angle), sin(angle)) * distance,
                )
            }
        }

        if (style.glow && state.status == GameStatus.GAME_OVER) {
            drawRoundRect(color = Color(0x33FF3B30), cornerRadius = corner)
        }
    }
}

private fun Color.compositeOn(background: Color) = Color(
    red = red * alpha + background.red * (1 - alpha),
    green = green * alpha + background.green * (1 - alpha),
    blue = blue * alpha + background.blue * (1 - alpha),
)

/** Latido de la comida; fijo en 0 si la calidad no lo usa. */
@Composable
private fun foodPulse(enabled: Boolean): State<Float> {
    if (!enabled) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "food").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
}
