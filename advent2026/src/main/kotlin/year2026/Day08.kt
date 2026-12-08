package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day08 : AdventDay(2026, 8, "Word Pass") {
    private data class PasswordInfo(
        val seed: String,
        val start: Long,
        val length: Int,
    ) {
        companion object {
            fun parse(input: InputRepresentation): PasswordInfo =
                input.lines.let { [first, second, third] ->
                    PasswordInfo(
                        first.split(": ")[1],
                        second.split(": ")[1].toLong(),
                        third.split(": ")[1].toInt(),
                    )
                }
        }

        fun computePw(): String {
            val roundsNeededToGenerate = (0..start).first { seed.length + (it*(it + 1L))/2 >= length + start}
            val pwIndices: LongRange = start..<start + length
            return buildString {
                for (i in pwIndices) {
                    var index = i
                    for (round in roundsNeededToGenerate downTo 0) {
                        val prevLength = ((round - 1)*round)/2 + seed.length
                        if (index <= prevLength) continue
                        val indexInCopy = index - prevLength
                        val indexInCopiedPart = round - indexInCopy
                        index = round + indexInCopiedPart
                    }
                    assert(index.toInt() - 1 in seed.indices) { "found invalid index: $index" }
                    this.append(seed[index.toInt() - 1])
                }
            }
        }
    }

    override fun part1(input: InputRepresentation): String {
        val info = PasswordInfo.parse(input)
        return info.computePw()
    }

    override fun part2(input: InputRepresentation): String {
        val info = PasswordInfo.parse(input)
        val newStartInfo = info.copy(start = info.start + 100_000_000_000_000)
        return newStartInfo.computePw()
    }
}

fun main() = Day08.run()
