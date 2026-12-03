package year2019

import adventday.AdventDay
import adventday.InputRepresentation
import year2019.computer.IntComputer

object Day13 : AdventDay(2019, 13, "Care Package") {
    override fun part1(input: InputRepresentation): Long {
        val output = mutableListOf<Long>()
        IntComputer.parse(input, output::add)
            .simulateUntilHalt()
        return output.chunked(3).count { (_, _, tileId) ->
            tileId == 2L
        }.toLong()
    }

    override fun part2(input: InputRepresentation): Long =
        TODO("Not yet implemented")
}

fun main() = Day13.run()
