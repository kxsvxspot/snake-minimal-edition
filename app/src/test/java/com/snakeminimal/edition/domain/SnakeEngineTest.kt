package com.snakeminimal.edition.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnakeEngineTest {
    private val engine = SnakeEngine(boardSize = 9, random = Random(7))

    private fun state(
        snake: List<Cell>,
        direction: Direction = Direction.RIGHT,
        food: Cell = Cell(0, 0),
    ) = GameState(boardSize = 9, snake = snake, direction = direction, food = food)

    @Test
    fun newGameStartsRunningWithFreeFood() {
        val game = engine.newGame()
        assertEquals(GameStatus.RUNNING, game.status)
        assertEquals(3, game.snake.size)
        assertNotNull(game.food)
        assertTrue(game.food !in game.snake)
    }

    @Test
    fun eatingGrowsAndScores() {
        val start = state(listOf(Cell(3, 3), Cell(2, 3)), food = Cell(4, 3))
        val next = engine.tick(start)
        assertEquals(3, next.snake.size)
        assertEquals(10, next.score)
        assertEquals(1, next.foodEaten)
        assertTrue(next.food !in next.snake)
    }

    @Test
    fun reverseTurnIsIgnored() {
        val start = state(listOf(Cell(3, 3), Cell(2, 3)))
        assertEquals(start, engine.turn(start, Direction.LEFT))
    }

    @Test
    fun quickTurnsAreAppliedInOrder() {
        var game = state(listOf(Cell(3, 3), Cell(2, 3), Cell(1, 3)))
        game = engine.turn(game, Direction.UP)
        game = engine.turn(game, Direction.LEFT)
        game = engine.tick(engine.tick(game))
        assertEquals(Cell(2, 2), game.snake.first())
        assertEquals(GameStatus.RUNNING, game.status)
    }

    @Test
    fun wallEndsGame() {
        val next = engine.tick(state(listOf(Cell(8, 3), Cell(7, 3))))
        assertEquals(GameStatus.GAME_OVER, next.status)
    }

    @Test
    fun bodyEndsGame() {
        val snake = listOf(Cell(3, 3), Cell(3, 4), Cell(4, 4), Cell(4, 3), Cell(4, 2))
        val next = engine.tick(state(snake, direction = Direction.RIGHT))
        assertEquals(GameStatus.GAME_OVER, next.status)
    }

    @Test
    fun movingIntoVacatingTailIsAllowed() {
        val snake = listOf(Cell(3, 3), Cell(3, 4), Cell(4, 4), Cell(4, 3))
        val next = engine.tick(state(snake, direction = Direction.RIGHT))
        assertEquals(GameStatus.RUNNING, next.status)
    }

    @Test
    fun pausedGameDoesNotMove() {
        val paused = engine.pause(engine.newGame())
        assertEquals(paused, engine.tick(paused))
    }

    @Test
    fun fillingTheBoardWins() {
        val small = SnakeEngine(boardSize = 5)
        // Recorrido en zigzag que deja libre solo (4,4).
        val path = (0 until 5).flatMap { y ->
            val xs = if (y % 2 == 0) (0 until 5) else (4 downTo 0)
            xs.map { x -> Cell(x, y) }
        }
        val start = GameState(
            boardSize = 5,
            snake = path.dropLast(1).reversed(),
            direction = Direction.RIGHT,
            food = path.last(),
        )
        assertEquals(GameStatus.WON, small.tick(start).status)
    }

    @Test
    fun speedIncreasesWithLevelButHasALimit() {
        assertEquals(2, Difficulty.levelFor(Difficulty.FOOD_PER_LEVEL))
        assertTrue(Difficulty.tickMillis(2) < Difficulty.tickMillis(1))
        assertEquals(80L, Difficulty.tickMillis(100))
    }
}
