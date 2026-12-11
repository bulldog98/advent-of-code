package year2026

import adventday.AdventDay
import adventday.InputRepresentation
import helper.numbers.toAllLongs

fun LongRange.lessThan(v: Long): LongRange? {
    if (first >= v) return null
    return first..minOf(last, v - 1)
}

fun LongRange.greaterThan(v: Long): LongRange? {
    if (last <= v) return null
    return maxOf(first, v + 1)..last
}

class LongRangeUnion {
    private val ranges = mutableListOf<LongRange>()

    fun insert(range: LongRange) {
        if (range.isEmpty()) return

        var start = range.first
        var end = range.last

        // find the first range that overlaps or borders the new range
        var i = 0
        while (i < ranges.size && isBeforeWithGap(ranges[i].last, start)) {
            i++
        }

        val mergeStart = i

        // merge all ranges that can be merged.
        while (i < ranges.size && overlapsOrTouches(end, ranges[i])) {
            start = minOf(start, ranges[i].first)
            end = maxOf(end, ranges[i].last)
            i++
        }

        ranges.subList(mergeStart, i).clear()
        ranges.add(mergeStart, start..end)
    }

    fun toList(): List<LongRange> = ranges.toList()

    private fun isBeforeWithGap(rangeEnd: Long, newStart: Long): Boolean =
        rangeEnd < newStart && rangeEnd + 1 < newStart

    private fun overlapsOrTouches(end: Long, range: LongRange): Boolean =
        range.first <= end || range.first == end + 1
}

object Day11 : AdventDay(2026, 11, "Sprawling Warehouse") {
    private const val PI_ID = 2026L

    enum class Operation(val computation: (Long, Long) -> Long) {
        ADDITION(Long::plus),
        SUBTRACTION({ constant, acc -> constant - acc }),
    }
    enum class Condition {
        LESS_THAN,
        GREATER_THAN,
        NONE
    }

    data class Instruction(val operation: Operation, val value: Long, val condition: Condition, val comp: Long = 0) {
        fun computeOnAcc(acc: Long): Long = when (condition) {
            Condition.NONE -> operation.computation(value, acc)
            Condition.LESS_THAN -> if (acc < comp) operation.computation(value, acc) else acc
            Condition.GREATER_THAN -> if (acc > comp) operation.computation(value, acc) else acc
        }

        companion object {
            private fun String.extractCondition(): Condition = when {
                '<' in this -> Condition.LESS_THAN
                '>' in this -> Condition.GREATER_THAN
                else -> Condition.NONE
            }

            fun parse(input: String): Instruction = Instruction(
                if ('+' in input) Operation.ADDITION else Operation.SUBTRACTION,
                input.toAllLongs().first(),
                input.extractCondition(),
                input.toAllLongs().drop(1).firstOrNull() ?: 0L,
            )
        }
    }

    override fun part1(input: InputRepresentation): Long = input
        .lines
        .map(Instruction::parse)
        .fold(PI_ID) { acc, instruction -> instruction.computeOnAcc(acc) }

    override fun part2(input: InputRepresentation): List<LongRange> {
        val instructions = input.lines.map(Instruction::parse)
        var ranges = LongRangeUnion()
        ranges.insert(PI_ID..PI_ID)
        for ((val operation, val value, val condition, val comp) in instructions.reversed()) {
            val newRanges = LongRangeUnion()
            for (range in ranges.toList()) {
                val reverseInstruction = when (operation) {
                    // acc = prev + x <-> prev = acc - x
                    Operation.ADDITION -> range.first - value..range.last - value
                    // acc = x - prev <-> prev = x - acc
                    Operation.SUBTRACTION -> value - range.last..value - range.first
                }
                when (condition) {
                    Condition.NONE -> newRanges.insert(reverseInstruction)
                    Condition.LESS_THAN -> {
                        reverseInstruction.lessThan(comp)?.also { newRanges.insert(it) }
                        range.greaterThan(comp - 1)?.also { newRanges.insert(it) }
                    }
                    Condition.GREATER_THAN -> {
                        reverseInstruction.greaterThan(comp)?.also { newRanges.insert(it) }
                        range.lessThan(comp + 1)?.also { newRanges.insert(it) }
                    }
                }
            }
            ranges = newRanges
        }
        return ranges.toList()
    }

    override fun part2DisplayModification(part2Output: Any): Long =
        @Suppress("UNCHECKED_CAST")
        (part2Output as List<LongRange>).fold(0L) { acc, range ->
            acc + (range.last - range.first + 1)
        }
}

fun main() = Day11.run()