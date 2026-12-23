package com.snakeminimal.edition.ui.game

import com.snakeminimal.edition.domain.GraphicsQuality

/** Qué se dibuja en cada nivel de calidad. */
data class GraphicsStyle(
    val shadows: Boolean,
    val transitions: Boolean,
    val foodPulse: Boolean,
    val eatRing: Boolean,
    val glow: Boolean,
    val highlights: Boolean,
    val particleCount: Int,
) {
    val hasEffects: Boolean get() = eatRing || particleCount > 0

    companion object {
        fun of(quality: GraphicsQuality): GraphicsStyle = when (quality) {
            GraphicsQuality.LOW -> GraphicsStyle(
                shadows = false, transitions = false, foodPulse = false,
                eatRing = false, glow = false, highlights = false, particleCount = 0,
            )
            GraphicsQuality.MEDIUM -> GraphicsStyle(
                shadows = true, transitions = true, foodPulse = true,
                eatRing = true, glow = false, highlights = false, particleCount = 0,
            )
            GraphicsQuality.HIGH -> GraphicsStyle(
                shadows = true, transitions = true, foodPulse = true,
                eatRing = true, glow = true, highlights = true, particleCount = 16,
            )
        }
    }
}
