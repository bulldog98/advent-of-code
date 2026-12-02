package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day01 : AdventDay(2026, 1, "Dusty Shed") {
    private fun InputRepresentation.asCountedMap(): Map<Long, Int> =
        lines.map(String::toLong)
            .groupBy { it }
            .mapValues { it.value.size }

    override fun part1(input: InputRepresentation): Long =
        input.asCountedMap()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .fold(1L) { a, b -> a * b.key }

    override fun part2(input: InputRepresentation): Long =
        input.asCountedMap()
            .entries
            .sortedBy { it.value }
            .take(3)
            .fold(1L) { a, b -> a * b.key }
}

fun main() = Day01.run()