package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class Day09Test {
    private val day = Day09

    @Nested
    inner class Part1 {
        @Test
        fun `first example`() = assertEquals(290521L, day.testPart1("first_example"))

        @Test
        fun `tiny example`() = assertEquals(50104L, day.testPart1("tiny_example"))

        @Test
        fun `larger example`() = assertEquals(1853455L, day.testPart1("larger_example"))
    }

    @Nested
    inner class Part2 {
        @Test
        fun `first example`() = assertEquals(662985L, day.testPart2("first_example"))

        @Test
        fun `larger example`() = assertEquals(2663193L, day.testPart2("larger_example"))
    }
}
