package year2026

import NotYetImplemented
import adventday.AdventDay
import adventday.InputRepresentation

object Day08 : AdventDay(2026, 8, "Word Pass") {
    private data class PasswordInfo(
        val seed: String,
        val start: Int,
        val length: Int,
    ) {
        companion object {
            fun parse(input: InputRepresentation): PasswordInfo =
                input.lines.let { [first, second, third] ->
                    PasswordInfo(
                        first.split(": ")[1],
                        second.split(": ")[1].toInt(),
                        third.split(": ")[1].toInt(),
                    )
                }
        }

        fun expandSequence() = generateSequence(seed + seed[0] to 1) { [seed, round] ->
            seed + seed.substring(round, 2 * round + 1).reversed() to round + 1
        }
    }

    override fun part1(input: InputRepresentation): String {
        val info = PasswordInfo.parse(input)
        val readOutString = info.expandSequence().first { it.first.length >= info.length + info.start }.first
        return readOutString.substring(info.start - 1, info.start + info.length - 1)
    }

    override fun part2(input: InputRepresentation): Any =
        NotYetImplemented
}

fun main() = Day08.run()
