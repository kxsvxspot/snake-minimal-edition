package com.snakeminimal.edition.ui.game

import com.snakeminimal.edition.domain.Cell
import kotlin.math.hypot

/** Punto en unidades de casilla (el centro de la casilla 0 es 0.5). */
data class Vec(val x: Float, val y: Float) {
    operator fun plus(o: Vec) = Vec(x + o.x, y + o.y)
    operator fun minus(o: Vec) = Vec(x - o.x, y - o.y)
    operator fun times(k: Float) = Vec(x * k, y * k)
    fun length(): Float = hypot(x, y)
    fun normalized(): Vec = length().let { if (it < 1e-4f) Vec(0f, 0f) else this * (1f / it) }
}

/** Geometría visual de la serpiente. No afecta a las colisiones. */
object SnakeGeometry {
    private fun center(cell: Cell) = Vec(cell.x + 0.5f, cell.y + 0.5f)

    private fun lerp(a: Vec, b: Vec, t: Float) = a + (b - a) * t

    /**
     * Recorrido de cabeza a cola entre el paso anterior (progress 0) y el actual (1).
     * La cabeza y la cola avanzan; los vértices intermedios quedan fijos.
     */
    fun trail(previous: List<Cell>, current: List<Cell>, progress: Float): List<Vec> {
        if (current.size < 2 || previous == current) return current.map(::center)
        val t = progress.coerceIn(0f, 1f)
        val points = ArrayList<Vec>(current.size + 1)
        points.add(lerp(center(current[1]), center(current[0]), t))
        for (i in 1 until current.size) points.add(center(current[i]))
        val oldTail = previous.last()
        if (oldTail != current.last()) {
            points.add(lerp(center(oldTail), center(current.last()), t))
        }
        return points
    }

    /** Redondea las esquinas y devuelve puntos muy próximos a lo largo del recorrido. */
    fun smooth(trail: List<Vec>, spacing: Float = 0.2f): List<Vec> {
        if (trail.size < 2) return trail
        val out = ArrayList<Vec>()
        var from = trail.first()
        out.add(from)
        fun lineTo(to: Vec) {
            val steps = ((to - from).length() / spacing).toInt()
            for (s in 1..steps) out.add(lerp(from, to, s / (steps + 1f)))
            out.add(to)
            from = to
        }
        for (i in 1 until trail.lastIndex) {
            val corner = trail[i]
            val before = trail[i - 1] - corner
            val after = trail[i + 1] - corner
            val radius = minOf(0.5f, before.length(), after.length())
            val start = corner + before.normalized() * radius
            val end = corner + after.normalized() * radius
            lineTo(start)
            // Curva cuadrática con el vértice como punto de control.
            for (s in 1..4) {
                val t = s / 4f
                out.add(lerp(lerp(start, corner, t), lerp(corner, end, t), t))
            }
            from = end
        }
        lineTo(trail.last())
        return out
    }

    /** Hacia dónde mira la cabeza, siguiendo la curva del giro. */
    fun heading(points: List<Vec>, fallback: Vec): Vec {
        val head = points.firstOrNull() ?: return fallback
        val behind = points.firstOrNull { (head - it).length() > 0.35f } ?: return fallback
        return (head - behind).normalized()
    }
}
