package year2026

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

    private fun List<String>.commonSymbolAt(pos: Int): Char? {
        val chars = this.map { it.getOrNull(pos) ?: '?' }
        if (chars.all { it == '?' }) return '?'
        val potentialChar = chars.first { it != '?' }
        if (chars.all { it == '?' || it == potentialChar })
            return potentialChar
        return null
    }

    private fun List<String>.printInstruction(): List<String> {
        val instruction = this.first().mapIndexed { index, _ -> this.commonSymbolAt(index) }
        if (instruction.any { it == null }) return emptyList()
        return listOf(instruction.joinToString("").replace("?", "r"))
    }

    override fun part1(input: InputRepresentation): Long = input
        .lineSequence
        .map { line ->
            line.minimalPrintInstruction()
        }.sumOf {
            it.minOf { it.length.toLong() }
        }

    override fun part2(input: InputRepresentation): Long {
        val barcode = input.lineSequence.joinToString("")
        var length = 1L
        while (length < barcode.length) {
            val parts = barcode.chunked(length.toInt())
            val results = parts.printInstruction()
            if (results.isNotEmpty()) {
                return results.minOf { it.length.toLong() }
            }
            length++
        }
        return length
    }
}

fun main() = Day04.run()