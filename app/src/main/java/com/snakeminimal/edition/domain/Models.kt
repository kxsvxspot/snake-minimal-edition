package com.snakeminimal.edition.domain

/** Casilla del tablero. (0,0) es la esquina superior izquierda. */
data class Cell(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: Direction): Boolean = dx + other.dx == 0 && dy + other.dy == 0
}

enum class GameStatus { RUNNING, PAUSED, GAME_OVER, WON }

data class GameState(
    val boardSize: Int,
    /** La cabeza es el primer elemento. */
    val snake: List<Cell>,
    val direction: Direction,
    /** Giros pendientes, para no perder pulsaciones rápidas. */
    val queuedTurns: List<Direction> = emptyList(),
    val food: Cell?,
    val score: Int = 0,
    val foodEaten: Int = 0,
    val status: GameStatus = GameStatus.RUNNING,
) {
    val level: Int get() = Difficulty.levelFor(foodEaten)
    val isFinished: Boolean get() = status == GameStatus.GAME_OVER || status == GameStatus.WON
}
