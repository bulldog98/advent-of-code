package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Day04Test {
    private val day = Day04

    @Test
    fun part1() = assertEquals(16L, day.testPart1())

    @Test
    fun part2() = assertEquals(16L, day.testPart2("example2"))
}