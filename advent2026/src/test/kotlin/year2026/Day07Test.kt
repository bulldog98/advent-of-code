package year2026

import Point2D
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Day07Test {
    private val day = Day07

    @Test
    fun part1() = assertEquals(Point2D(10185,13797), day.testPart1())
}