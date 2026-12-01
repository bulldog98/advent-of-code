package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day01 : AdventDay(2026, 1, "") {
    override fun part1(input: InputRepresentation): Long {
        val ids = input.lines.map(String::toLong)
        val counts = ids.groupBy { it }.mapValues { it.value.size }
        val sorted = counts.entries.sortedByDescending { it.value }.take(3)
        return sorted.fold(1L) { cur, it -> it.key * cur  }
    }

    override fun part2(input: InputRepresentation): Long {
        val ids = input.lines.map(String::toLong)
        val counts = ids.groupBy { it }.mapValues { it.value.size }
        val sorted = counts.entries.sortedBy { it.value }.take(3)
        return sorted.fold(1L) { cur, it -> it.key * cur  }
    }
}

fun main() = Day01.run()