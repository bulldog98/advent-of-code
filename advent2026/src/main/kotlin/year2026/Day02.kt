package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day02 : AdventDay(2026, 2, "Fulminating Farmland") {
    enum class WayPoint(val char: Char) {
        RED('r'),
        ORANGE('o'),
        YELLOW('y'),
        GREEN('g'),
        BLUE('b'),
        VIOLET('v');

        operator fun plus(point: WayPoint): Int = when (point) {
            this -> 6
            else -> (point.ordinal - this.ordinal + 6) % 6
        }

        companion object {
            fun parse(char: Char): WayPoint = when (char) {
                'r' -> RED
                'o' -> ORANGE
                'y' -> YELLOW
                'g' -> GREEN
                'b' -> BLUE
                'v' -> VIOLET
                else -> throw NotImplementedError()
            }
        }
    }

    private fun MutableList<WayPoint>.runProgram(
        selectNextWayPoint: (List<WayPoint>, WayPoint) -> WayPoint = { it, _ -> it.first() }
    ): Long {
        var distance = 0L
        var position = WayPoint.RED
        while (this.isNotEmpty()) {
            val nextWayPoint = selectNextWayPoint(this, position)
            val oldWaypoint = position
            position = nextWayPoint
            this -= position
            distance += oldWaypoint + nextWayPoint
        }
        return distance
    }

    override fun part1(input: InputRepresentation): Long = input
        .lines[0]
        .map(WayPoint::parse)
        .toMutableList()
        .runProgram()

    override fun part2(input: InputRepresentation): Long = input
        .lines[0]
        .map(WayPoint::parse)
        .toMutableList()
        .runProgram { program, waypoint ->
            program.maxBy { waypoint + it }
        }
}

fun main() = Day02.run()