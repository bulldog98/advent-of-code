package year2026

import NotYetImplemented
import adventday.AdventDay
import adventday.InputRepresentation

object Day04 : AdventDay(2026, 4, "Perilous Pier") {
    private fun String.canProduce(other: String): Boolean {
        if (this.isEmpty()) return false
        val repeats = other.length / this.length
        return this.repeat(repeats + 1).zip(other).all { (a, b) -> a == b || b == '?' }
    }

    const val COLORS = "roygbv"
    private fun String.minimalPrintInstruction(
        constructedInstruction: List<String> = emptyList(),
        instructionToPosition: Int = 0
    ): List<String> {
        if (constructedInstruction.any { it.canProduce(this) }) return constructedInstruction.filter { it.canProduce(this) }
        if (instructionToPosition == this.length) return constructedInstruction
        if (this.isEmpty()) return constructedInstruction
        if (constructedInstruction.isEmpty()) {
            if (this.first() == '?') {
                return this.minimalPrintInstruction(COLORS.map { "$it" }, 1)
            }
            return this.minimalPrintInstruction(listOf("${this.first()}"), 1)
        }
        if (this[instructionToPosition] != '?')
            return this.minimalPrintInstruction(constructedInstruction.map { "$it${this[instructionToPosition]}" }, instructionToPosition + 1)
        return this.minimalPrintInstruction(constructedInstruction.flatMap { prefix -> COLORS.map { "$prefix$it" } }, instructionToPosition + 1)
    }
    private val enumerateInstructions: Sequence<String> = sequence {
        COLORS.forEach { color -> yield(color.toString()) }
        enumerateInstructions.forEach { instruction ->
            COLORS.forEach { color ->
                yield("$color$instruction")
            }
        }
    }

    override fun part1(input: InputRepresentation): Long = input
        .lineSequence
        .map { line ->
            line.minimalPrintInstruction()
        }.sumOf {
            it.minOf { it.length.toLong() }
        }

    override fun part2(input: InputRepresentation): Any =
        NotYetImplemented
}

fun main() = Day04.run()