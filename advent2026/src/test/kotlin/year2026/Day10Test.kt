package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class Day10Test {
    private val day = Day10

    @Nested
    inner class CrossProduct {
        @Test
        fun `empty works`() = with(day) {
            assertEquals(emptyList<Pair<Int, Int>>(), emptyList<Int>().crossProduct(emptyList<Int>()).toList())
        }

        @Test
        fun `single works`() = with(day) {
            assertEquals(listOf(listOf(1 to 1)), listOf(1).crossProduct(listOf(1)).toList())
        }
    }

    @Test
    fun part1() = assertEquals(48384L, day.testPart1())

    @Test
    fun part2() = assertEquals(21L*16*34, day.testPart2())
}
