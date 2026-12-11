package year2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf

class Day11Test {
    private val day = Day11
    private val expectedLocationIds = setOf<Long>(412, 415, 416, 421, 422, 423, 424, 429, 430, 433, 438, 441, 442, 447,
        448, 449, 450, 455, 456, 459, 460, 463, 464, 469, 470, 471, 472, 477,
        478, 481, 486, 489, 490, 495, 496, 497, 498, 503, 504, 507)

    @Nested
    inner class LessThan {
        @Test
        fun `ranges below are unaffected`() = assertEquals(10L..40, (10L..40).lessThan(50))
        @Test
        fun `ranges above return null`() = assertEquals(null, (10L..40).lessThan(0))
        @Test
        fun `ranges where lowest element is check is null`() = assertEquals(null, (10L..40).lessThan(10L))
        @Test
        fun `ranges 3`() = assertEquals(10L..39, (10L..40).lessThan(40L))
        @Test
        fun `ranges middle does the right thing`() = assertEquals(10L..19, (10L..40).lessThan(20L))
    }

    @Nested
    inner class GreaterThan {
        @Test
        fun `ranges below return null`() = assertEquals(null, (10L..40).greaterThan(50))
        @Test
        fun `ranges above are unaffected`() = assertEquals(10L..40, (10L..40).greaterThan(0))
        @Test
        fun `ranges where lowest element is check is null`() = assertEquals(11L..40, (10L..40).greaterThan(10L))
        @Test
        fun `ranges 3`() = assertEquals(11L..40, (10L..40).greaterThan(10L))
        @Test
        fun `ranges middle does the right thing`() = assertEquals(21L..40, (10L..40).greaterThan(20L))
    }

    @Test
    fun part1() = assertEquals(3545L, day.testPart1())

    @Test
    fun part2() {
        val returnValue = day.testPart2() as List<*>
        assertInstanceOf<LongRange>(returnValue.first())
        @Suppress("UNCHECKED_CAST")
        val asLongRangeList = returnValue as List<LongRange>
        val resultingIds = asLongRangeList.flatten().toSet()
        assertEquals(expectedLocationIds, resultingIds)
    }
}