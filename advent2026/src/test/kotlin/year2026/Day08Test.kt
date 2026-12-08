package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Day08Test {
    private val day = Day08

    @Test
    fun part1() = assertEquals("dceacbed", day.testPart1())

    @Test
    fun part2() = assertEquals("edebcaac", day.testPart2())
}
