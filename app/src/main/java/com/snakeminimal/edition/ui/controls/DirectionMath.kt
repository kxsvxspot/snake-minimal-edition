package com.snakeminimal.edition.ui.controls

import com.snakeminimal.edition.domain.Direction
import kotlin.math.abs

/** Dirección dominante de un desplazamiento, o null si no supera el umbral. */
fun directionFor(dx: Float, dy: Float, threshold: Float): Direction? = when {
    maxOf(abs(dx), abs(dy)) < threshold -> null
    abs(dx) > abs(dy) -> if (dx > 0) Direction.RIGHT else Direction.LEFT
    else -> if (dy > 0) Direction.DOWN else Direction.UP
}
