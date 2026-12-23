package com.snakeminimal.edition.domain

/** Dificultad progresiva: cada nivel acorta el intervalo entre pasos. */
object Difficulty {
    const val FOOD_PER_LEVEL = 5
    private const val START_INTERVAL_MS = 220L
    private const val STEP_MS = 14L
    private const val MIN_INTERVAL_MS = 80L
    private const val POINTS_PER_LEVEL = 10

    fun levelFor(foodEaten: Int): Int = 1 + foodEaten / FOOD_PER_LEVEL

    fun tickMillis(level: Int): Long =
        (START_INTERVAL_MS - (level - 1) * STEP_MS).coerceAtLeast(MIN_INTERVAL_MS)

    fun pointsFor(level: Int): Int = level * POINTS_PER_LEVEL
}
