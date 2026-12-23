package com.snakeminimal.edition.domain

import kotlin.random.Random

/** Reglas del juego, sin dependencias de Android. Cada función devuelve un estado nuevo. */
class SnakeEngine(
    private val boardSize: Int = DEFAULT_BOARD_SIZE,
    private val random: Random = Random.Default,
) {
    init {
        require(boardSize >= 5) { "El tablero debe medir al menos 5x5" }
    }

    fun newGame(): GameState {
        val middle = boardSize / 2
        val snake = List(INITIAL_LENGTH) { Cell(middle - it, middle) }
        return GameState(
            boardSize = boardSize,
            snake = snake,
            direction = Direction.RIGHT,
            food = spawnFood(snake),
        )
    }

    /** Encola un giro. Ignora repeticiones y medias vueltas. */
    fun turn(state: GameState, direction: Direction): GameState {
        if (state.status != GameStatus.RUNNING) return state
        if (state.queuedTurns.size >= MAX_QUEUED_TURNS) return state
        val last = state.queuedTurns.lastOrNull() ?: state.direction
        if (direction == last || direction.isOpposite(last)) return state
        return state.copy(queuedTurns = state.queuedTurns + direction)
    }

    /** Avanza la serpiente una casilla. */
    fun tick(state: GameState): GameState {
        if (state.status != GameStatus.RUNNING) return state

        val direction = state.queuedTurns.firstOrNull() ?: state.direction
        val remaining = state.queuedTurns.drop(1)
        val head = state.snake.first()
        val next = Cell(head.x + direction.dx, head.y + direction.dy)
        val eats = next == state.food

        // Si no come, la cola se mueve y su casilla queda libre.
        val body = if (eats) state.snake else state.snake.dropLast(1)
        val hitsWall = next.x !in 0 until state.boardSize || next.y !in 0 until state.boardSize
        if (hitsWall || next in body) {
            return state.copy(
                direction = direction,
                queuedTurns = emptyList(),
                status = GameStatus.GAME_OVER,
            )
        }

        val snake = listOf(next) + body
        if (!eats) {
            return state.copy(snake = snake, direction = direction, queuedTurns = remaining)
        }

        val food = spawnFood(snake)
        return state.copy(
            snake = snake,
            direction = direction,
            queuedTurns = remaining,
            food = food,
            score = state.score + Difficulty.pointsFor(state.level),
            foodEaten = state.foodEaten + 1,
            status = if (food == null) GameStatus.WON else GameStatus.RUNNING,
        )
    }

    fun pause(state: GameState): GameState =
        if (state.status == GameStatus.RUNNING) {
            state.copy(status = GameStatus.PAUSED, queuedTurns = emptyList())
        } else {
            state
        }

    fun resume(state: GameState): GameState =
        if (state.status == GameStatus.PAUSED) state.copy(status = GameStatus.RUNNING) else state

    private fun spawnFood(snake: List<Cell>): Cell? {
        val occupied = snake.toHashSet()
        val free = ArrayList<Cell>(boardSize * boardSize)
        for (y in 0 until boardSize) {
            for (x in 0 until boardSize) {
                val cell = Cell(x, y)
                if (cell !in occupied) free.add(cell)
            }
        }
        return if (free.isEmpty()) null else free[random.nextInt(free.size)]
    }

    companion object {
        const val DEFAULT_BOARD_SIZE = 17
        private const val INITIAL_LENGTH = 3
        private const val MAX_QUEUED_TURNS = 2
    }
}
