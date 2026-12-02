package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day02 : AdventDay(2026, 2, "Fulminating Farmland") {
    private const val BAND = "roygbvroygbv"

    private fun String.runProgram(): Long = fold(0L to 'r') { (position, curChar), nextChar ->
        val rest = BAND.substring(BAND.indexOfFirst { it == curChar } + 1)
        val curDistance = rest.indexOfFirst { c -> c == nextChar } + 1
        position + curDistance to nextChar
    }.first

    override fun part1(input: InputRepresentation): Long =
        input.lineSequence.first().runProgram()

    override fun part2(input: InputRepresentation): Long {
        val program = input.lines[0].toMutableList()
        var distance = 0L
        var position = 'r'
        while (program.isNotEmpty()) {
            val nextWaypoint = program.maxBy {
                val rest = BAND.substring(BAND.indexOfFirst { it == position } + 1)
                rest.indexOfFirst { c -> c == it } + 1
            }
            val rest = BAND.substring(BAND.indexOfFirst { it == position } + 1)
            position = nextWaypoint
            program -= position
            distance += rest.indexOfFirst { c -> c == nextWaypoint } + 1
        }
        return distance
    }
}

fun main() = Day02.run()