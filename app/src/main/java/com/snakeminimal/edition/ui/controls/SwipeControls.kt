package com.snakeminimal.edition.ui.controls

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.snakeminimal.edition.domain.Direction

/** Permite encadenar varios giros sin levantar el dedo. */
@Composable
fun Modifier.swipeControls(onDirection: (Direction) -> Unit): Modifier {
    val callback by rememberUpdatedState(onDirection)
    return pointerInput(Unit) {
        var travel = Offset.Zero
        detectDragGestures(
            onDragStart = { travel = Offset.Zero },
        ) { change, amount ->
            change.consume()
            travel += amount
            directionFor(travel.x, travel.y, 24.dp.toPx())?.let {
                callback(it)
                travel = Offset.Zero
            }
        }
    }
}
