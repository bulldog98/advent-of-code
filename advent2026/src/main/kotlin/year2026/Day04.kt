package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day04 : AdventDay(2026, 4, "Perilous Pier") {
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

    private fun String.minimalPrintInstructionLength(): Long {
        var currentLength = 1L
        while (currentLength < length) {
            val parts = chunked(currentLength.toInt())
            val results = parts.printInstruction()
            if (results.isNotEmpty()) {
                return results.minOf { it.length.toLong() }
            }
            currentLength++
        }
        return currentLength
    }

    override fun part1(input: InputRepresentation): Long = input
        .lineSequence
        .sumOf { line ->
            line.minimalPrintInstructionLength()
        }

    override fun part2(input: InputRepresentation): Long = input
        .lineSequence
        .joinToString("")
        .minimalPrintInstructionLength()
}

fun main() = Day04.run()