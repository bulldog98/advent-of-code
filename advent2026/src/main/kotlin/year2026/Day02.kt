package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day02 : AdventDay(2026, 2, "Fulminating Farmland") {
    val band = "roygbvroygbv"

    override fun part1(input: InputRepresentation): Long =
        input.lineSequence.first().fold(0L to 'r') { (position, curChar), nextChar ->
            val rest = band.substring(band.indexOfFirst { it == curChar } + 1)
            val curDistance = rest.indexOfFirst { c -> c == nextChar } + 1
            position + curDistance to nextChar
        }.first

    override fun part2(input: InputRepresentation): Long =
        TODO()
}

fun main() = Day02.run()