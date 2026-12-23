package com.snakeminimal.edition.ui

import com.snakeminimal.edition.domain.Cell
import com.snakeminimal.edition.ui.game.SnakeGeometry
import com.snakeminimal.edition.ui.game.Vec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SnakeGeometryTest {
    private val previous = listOf(Cell(3, 3), Cell(2, 3), Cell(1, 3))
    private val current = listOf(Cell(3, 2), Cell(3, 3), Cell(2, 3))

    @Test
    fun interpolationStartsAndEndsOnTheCells() {
        val start = SnakeGeometry.trail(previous, current, 0f)
        assertEquals(Vec(3.5f, 3.5f), start.first())
        assertEquals(Vec(1.5f, 3.5f), start.last())
        val end = SnakeGeometry.trail(previous, current, 1f)
        assertEquals(Vec(3.5f, 2.5f), end.first())
        assertEquals(Vec(2.5f, 3.5f), end.last())
    }

    @Test
    fun cornersAreCurvedAndContinuous() {
        val points = SnakeGeometry.smooth(SnakeGeometry.trail(previous, current, 1f))
        assertTrue(Vec(3.5f, 3.5f) !in points)
        points.zipWithNext().forEach { (a, b) -> assertTrue((a - b).length() < 0.45f) }
    }

    @Test
    fun headFollowsTheTurn() {
        val points = SnakeGeometry.smooth(SnakeGeometry.trail(previous, current, 1f))
        val heading = SnakeGeometry.heading(points, Vec(1f, 0f))
        assertTrue(heading.y < -0.9f)
    }
}
