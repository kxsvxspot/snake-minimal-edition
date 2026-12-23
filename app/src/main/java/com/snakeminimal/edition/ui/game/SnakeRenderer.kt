package com.snakeminimal.edition.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.snakeminimal.edition.domain.Account
import com.snakeminimal.edition.domain.Catalog
import com.snakeminimal.edition.domain.ItemCategory
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos

/** Apariencia equipada. */
data class SnakeLook(
    val colorId: String = Catalog.COLOR_CLASSIC,
    val skinId: String = Catalog.SKIN_SOLID,
    val accessoryId: String = Catalog.ACCESSORY_NONE,
) {
    companion object {
        fun of(account: Account) = SnakeLook(
            colorId = account.equippedId(ItemCategory.COLOR),
            skinId = account.equippedId(ItemCategory.SKIN),
            accessoryId = account.equippedId(ItemCategory.ACCESSORY),
        )
    }
}

/** El color clásico sigue al tema; los demás son fijos. */
fun snakeColor(colorId: String, themeColor: Color): Color = when (colorId) {
    Catalog.COLOR_EMERALD -> Color(0xFF2FA66A)
    Catalog.COLOR_OCEAN -> Color(0xFF2F80C9)
    Catalog.COLOR_CORAL -> Color(0xFFE5675C)
    Catalog.COLOR_VIOLET -> Color(0xFF8E63CE)
    Catalog.COLOR_GOLD -> Color(0xFFD4A52C)
    else -> themeColor
}

/**
 * Dibuja la serpiente. La usan el tablero y las vistas previas de la tienda.
 * [points] va de cabeza a cola en unidades de casilla; [cell] es su tamaño en píxeles.
 */
fun DrawScope.drawSnake(
    points: List<Vec>,
    heading: Vec,
    cell: Float,
    look: SnakeLook,
    themeColor: Color,
    style: GraphicsStyle,
) {
    if (points.isEmpty()) return
    val base = snakeColor(look.colorId, themeColor)
    // Contraste contra el propio color (sirve para serpientes claras y oscuras).
    val isLight = base.red * 0.3f + base.green * 0.6f + base.blue * 0.1f > 0.55f
    val accent = lerp(base, if (isLight) Color.Black else Color.White, 0.3f)
    fun px(v: Vec) = Offset(v.x * cell, v.y * cell)

    if (style.shadows || style.glow) {
        val path = Path().apply {
            val first = px(points.first())
            moveTo(first.x, first.y)
            for (i in 1 until points.size) px(points[i]).let { lineTo(it.x, it.y) }
        }
        fun stroke(width: Float) = Stroke(width * cell, cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (style.glow) {
            drawPath(path, base.copy(alpha = 0.10f), style = stroke(1.5f))
            drawPath(path, base.copy(alpha = 0.14f), style = stroke(1.1f))
        }
        if (style.shadows) {
            val offset = cell * 0.14f
            val shadow = Path().apply { addPath(path, Offset(offset, offset)) }
            drawPath(shadow, Color.Black.copy(alpha = 0.22f), style = stroke(0.72f))
        }
    }

    // Distancia recorrida desde la cabeza, para segmentos y dibujos.
    val distances = FloatArray(points.size)
    for (i in 1 until points.size) {
        distances[i] = distances[i - 1] + (points[i] - points[i - 1]).length()
    }
    val length = distances.last()

    fun radiusAt(d: Float): Float {
        // La cola se afina y cada segmento tiene un leve abultamiento.
        val tail = ((length - d) / 2.5f).coerceIn(0f, 1f)
        val segment = 0.035f * cos(d * 2f * PI.toFloat() / 0.75f)
        return cell * (0.23f + 0.15f * tail + segment)
    }

    fun colorAt(d: Float): Color = when (look.skinId) {
        Catalog.SKIN_STRIPES -> if ((d / 0.75f).toInt() % 2 == 1) accent else base
        Catalog.SKIN_GRADIENT -> lerp(base, Color(0xFF35C6C6), (d / length.coerceAtLeast(1f)))
        else -> base
    }

    // De cola a cabeza, para que lo más cercano a la cabeza quede encima.
    for (i in points.indices.reversed()) {
        drawCircle(colorAt(distances[i]), radiusAt(distances[i]), px(points[i]))
    }

    // Detalles espaciados a intervalos regulares.
    var next = 0.75f
    for (i in points.indices) {
        val d = distances[i]
        if (d < next) continue
        next += 0.75f
        val at = px(points[i])
        val r = radiusAt(d)
        when (look.skinId) {
            Catalog.SKIN_DOTS -> drawCircle(accent, r * 0.42f, at)
            Catalog.SKIN_SCALES -> drawCircle(accent, r * 0.7f, at, style = Stroke(cell * 0.07f))
        }
        if (style.highlights) {
            drawCircle(Color.White.copy(alpha = 0.22f), r * 0.28f, at - Offset(r * 0.3f, r * 0.35f))
        }
    }

    drawHead(px(points.first()), heading, cell, base, look.accessoryId, style)
}

private fun DrawScope.drawHead(
    center: Offset,
    heading: Vec,
    cell: Float,
    color: Color,
    accessoryId: String,
    style: GraphicsStyle,
) {
    val degrees = atan2(heading.y, heading.x) * 180f / PI.toFloat()
    // Se dibuja mirando a la derecha y se gira hacia la dirección real.
    rotate(degrees, pivot = center) {
        fun at(x: Float, y: Float) = Offset(center.x + x * cell, center.y + y * cell)

        if (style.highlights) {
            val tongue = Color(0xFFE0485A)
            val width = cell * 0.07f
            drawLine(tongue, at(0.45f, 0f), at(0.68f, 0f), width, StrokeCap.Round)
            drawLine(tongue, at(0.68f, 0f), at(0.8f, -0.11f), width, StrokeCap.Round)
            drawLine(tongue, at(0.68f, 0f), at(0.8f, 0.11f), width, StrokeCap.Round)
        }
        drawOval(color, topLeft = at(-0.38f, -0.43f), size = Size(cell * 0.96f, cell * 0.86f))
        if (style.highlights) {
            drawOval(
                Color.White.copy(alpha = 0.2f),
                topLeft = at(-0.2f, -0.34f),
                size = Size(cell * 0.45f, cell * 0.22f),
            )
        }
        for (side in listOf(-1f, 1f)) {
            drawCircle(Color.White, cell * 0.15f, at(0.2f, side * 0.21f))
            drawCircle(Color(0xFF17181A), cell * 0.08f, at(0.25f, side * 0.21f))
        }

        when (accessoryId) {
            Catalog.ACCESSORY_GLASSES -> {
                val frame = Color(0xFF17181A)
                val line = Stroke(cell * 0.06f)
                drawCircle(frame, cell * 0.19f, at(0.21f, -0.21f), style = line)
                drawCircle(frame, cell * 0.19f, at(0.21f, 0.21f), style = line)
                drawLine(frame, at(0.21f, -0.03f), at(0.21f, 0.03f), cell * 0.06f)
            }
            Catalog.ACCESSORY_HORNS -> for (side in listOf(-1f, 1f)) {
                val horn = Path().apply {
                    at(-0.25f, side * 0.34f).let { moveTo(it.x, it.y) }
                    at(-0.42f, side * 0.72f).let { lineTo(it.x, it.y) }
                    at(0.02f, side * 0.38f).let { lineTo(it.x, it.y) }
                    close()
                }
                drawPath(horn, Color(0xFFF1E3C6))
            }
            Catalog.ACCESSORY_CROWN -> {
                val crown = Path().apply {
                    val outline = listOf(
                        -0.05f to -0.3f, -0.5f to -0.34f, -0.27f to -0.14f, -0.55f to 0f,
                        -0.27f to 0.14f, -0.5f to 0.34f, -0.05f to 0.3f,
                    )
                    outline.forEachIndexed { index, (x, y) ->
                        val p = at(x, y)
                        if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(crown, Color(0xFFF2C14E))
                drawRoundRect(
                    Color(0xFFB5852B),
                    topLeft = at(-0.09f, -0.3f),
                    size = Size(cell * 0.09f, cell * 0.6f),
                    cornerRadius = CornerRadius(cell * 0.04f),
                )
            }
        }
    }
}
