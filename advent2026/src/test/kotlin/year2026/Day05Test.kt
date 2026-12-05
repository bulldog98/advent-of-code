package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Day05Test {
    private val day = Day05

    @Test
    fun part1() = assertEquals(4268L, day.testPart1())

    @Test
    fun part2() = assertEquals(35332647L, day.testPart2())
}