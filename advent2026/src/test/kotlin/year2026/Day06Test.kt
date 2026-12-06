package year2026

import Point2D
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Day06Test {
    private val day = Day06(
        7,
        Point2D(11,20),
        Point2D(10,22),
        Point2D(12,20),
    )

    @Test
    fun part1() = assertEquals(6L, day.testPart1())
    @Test
    fun part2() = assertEquals(Point2D(12, 22), day.testPart2())
}