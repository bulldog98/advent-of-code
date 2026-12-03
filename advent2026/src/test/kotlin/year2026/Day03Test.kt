package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class Day03Test {
    private val day = Day03

    @Nested
    inner class Part1 {
        @Test
        fun `1 square #1`() = assertEquals(1L, day.testPart1("part1_1square1"))

        @Test
        fun `1 square #2`() = assertEquals(1L, day.testPart1("part1_1square2"))

        @Test
        fun `5 square`() = assertEquals(5L, day.testPart1("part1_5square"))
    }

    @Nested
    inner class Part2 {
        @Test
        fun `square 1 of part 1 still has 1 square`() = assertEquals(1L, day.testPart2("part1_1square1"))

        @Test
        fun `square 2 of part 1 still has 1 square`() = assertEquals(1L, day.testPart2("part1_1square2"))

        @Test
        fun `square with 5 squares in part 1 has 6 squares`() = assertEquals(6L, day.testPart2("part1_5square"))

        @Test
        fun `square with 5 squares example`() = assertEquals(5L, day.testPart2("part2_5squares"))

        @Test
        fun `square with 196 squares example`() = assertEquals(196L, day.testPart2("part2_196squares"))
    }
}