package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Day02Test {
    private val day = Day02

    @Test
    fun part1() = assertEquals(16L, day.testPart1())

    @Test
    fun part2_1() = assertEquals(32L, day.testPart2("part2_program1"))

    @Test
    fun part2_2() = assertEquals(33L, day.testPart2("part2_program2"))
}