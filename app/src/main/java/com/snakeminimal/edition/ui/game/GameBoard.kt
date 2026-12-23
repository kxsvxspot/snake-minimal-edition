package com.snakeminimal.edition.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.snakeminimal.edition.domain.GameState

@Composable
fun GameBoard(state: GameState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val cell = size.minDimension / state.boardSize
        drawRoundRect(color = colors.surfaceVariant, cornerRadius = CornerRadius(cell * 0.6f))

        state.food?.let { food ->
            drawCircle(
                color = colors.tertiary,
                radius = cell * 0.34f,
                center = Offset((food.x + 0.5f) * cell, (food.y + 0.5f) * cell),
            )
        }

        val gap = cell * 0.07f
        state.snake.forEachIndexed { index, part ->
            drawRoundRect(
                color = if (index == 0) colors.primary else colors.primary.copy(alpha = 0.72f),
                topLeft = Offset(part.x * cell + gap, part.y * cell + gap),
                size = Size(cell - gap * 2, cell - gap * 2),
                cornerRadius = CornerRadius(cell * if (index == 0) 0.38f else 0.26f),
            )
        }
    }
}
