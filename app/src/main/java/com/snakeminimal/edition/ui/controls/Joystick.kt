package com.snakeminimal.edition.ui.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.snakeminimal.edition.domain.Direction

@Composable
fun Joystick(onDirection: (Direction) -> Unit, modifier: Modifier = Modifier) {
    val callback by rememberUpdatedState(onDirection)
    var knob by remember { mutableStateOf(Offset.Zero) }
    val colors = MaterialTheme.colorScheme

    Canvas(
        modifier
            .size(160.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxTravel = size.width * 0.3f
                    var last: Direction? = null

                    var change = awaitFirstDown()
                    while (change.pressed) {
                        val offset = change.position - center
                        val distance = offset.getDistance()
                        knob = if (distance > maxTravel) offset * (maxTravel / distance) else offset

                        val direction = directionFor(offset.x, offset.y, maxTravel * 0.45f)
                        if (direction != null && direction != last) callback(direction)
                        last = direction

                        change.consume()
                        val event = awaitPointerEvent()
                        change = event.changes.firstOrNull { it.id == change.id } ?: break
                    }
                    knob = Offset.Zero
                }
            },
    ) {
        drawCircle(colors.surfaceVariant)
        drawCircle(colors.outline, radius = size.minDimension * 0.32f, alpha = 0.3f)
        drawCircle(colors.primary, radius = size.minDimension * 0.2f, center = center + knob)
    }
}
