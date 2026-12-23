package com.snakeminimal.edition.ui.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.snakeminimal.edition.R
import com.snakeminimal.edition.domain.Direction

@Composable
fun ArrowPad(onDirection: (Direction) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ArrowButton(Direction.UP, onDirection)
        Row(horizontalArrangement = Arrangement.spacedBy(68.dp)) {
            ArrowButton(Direction.LEFT, onDirection)
            ArrowButton(Direction.RIGHT, onDirection)
        }
        ArrowButton(Direction.DOWN, onDirection)
    }
}

@Composable
private fun ArrowButton(direction: Direction, onDirection: (Direction) -> Unit) {
    val callback by rememberUpdatedState(onDirection)
    val colors = MaterialTheme.colorScheme
    val (label, angle) = when (direction) {
        Direction.UP -> R.string.up to 0f
        Direction.RIGHT -> R.string.right to 90f
        Direction.DOWN -> R.string.down to 180f
        Direction.LEFT -> R.string.left to 270f
    }
    val description = stringResource(label)

    Box(
        Modifier
            .size(60.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.secondaryContainer)
            .semantics {
                contentDescription = description
                role = Role.Button
                onClick {
                    callback(direction)
                    true
                }
            }
            // Reacciona al tocar, no al soltar: menos latencia.
            .pointerInput(direction) {
                awaitEachGesture {
                    awaitFirstDown().consume()
                    callback(direction)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(20.dp)) {
            rotate(angle) {
                val triangle = Path().apply {
                    moveTo(size.width / 2f, size.height * 0.15f)
                    lineTo(size.width, size.height * 0.8f)
                    lineTo(0f, size.height * 0.8f)
                    close()
                }
                drawPath(triangle, colors.onSecondaryContainer)
            }
        }
    }
}
