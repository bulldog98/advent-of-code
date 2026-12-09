package year2026

import NotYetImplemented
import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import year2026.day09.Mainboard
import kotlin.collections.maxOf

object Day09 : AdventDay(2026, 9, "Peaceful Parlor") {
    private enum class Tiles(var char: Char, val basePrintTime: Long, val connectsToDirection: Set<Point2D>) {
        OBSTRUCTION('#', 0, emptySet()),
        DAMAGED_TRACE('.', 0, setOf(Point2D.DOWN, Point2D.UP, Point2D.LEFT, Point2D.RIGHT)),
        VERTICAL_TRACE('|', 2, setOf(Point2D.DOWN, Point2D.UP)),
        HORIZONTAL_TRACE('-', 3, setOf(Point2D.LEFT, Point2D.RIGHT)),
        TOP_LEFT_OUTER_CORNER_TRACE('F', 5, setOf(Point2D.DOWN, Point2D.RIGHT)),
        TOP_RIGHT_OUTER_CORNER_TRACE('7', 7, setOf(Point2D.DOWN, Point2D.LEFT)),
        BOTTOM_LEFT_OUTER_CORNER_TRACE('L', 11, setOf(Point2D.UP, Point2D.RIGHT)),
        BOTTOM_RIGHT_OUTER_CORNER_TRACE('J', 13, setOf(Point2D.UP, Point2D.LEFT)),
    }

    private fun InputRepresentation.parseBoard(): Map<Point2D, Tiles> =
        asCharMap { true }
            .mapValues { charEntry -> Tiles.entries.first { it.char == charEntry.value } }

    private val Map<Point2D, Tiles>.estimatedPrintTime: Long
        get() {
            val maxX = keys.maxOf { it.x }
            val maxY = keys.maxOf { it.y }
            return (0..maxX).sumOf { x ->
                (0..maxY).sumOf { y ->
                    val tile = get(Point2D(x, y)) ?: error("Invalid tile $x $y")
                    val positionFactor = 1 + y + 1000 * x
                    tile.basePrintTime * positionFactor
                }
            }
        }

    override fun part1(input: InputRepresentation): Long {
        val mainboard = input.parseBoard().toMutableMap()
        val xRange = 0..mainboard.maxOf { it.key.x }
        val yRange = 0..mainboard.maxOf { it.key.y }
        while (true) {
            // Deduce
            var found = false
            for (y in yRange) {
                if (found) continue
                for (x in xRange) {
                    if (found) continue
                    val point = Point2D(x, y)
                    if (mainboard[point] != Tiles.DAMAGED_TRACE) continue
                    val neighbours = point.cardinalNeighbors.filter { (val x1 = x, val y1 = y) -> x1 in xRange && y1 in yRange }
                        .filter { mainboard[it]?.connectsToDirection?.any { d -> d + it == point } ?: false }
                    val neighborsWithForcedConnection = neighbours.filter {
                        val tile = mainboard[it]
                        tile != null && tile != Tiles.DAMAGED_TRACE && tile.connectsToDirection.any { d -> d + it == point }
                    }
                    if (neighbours.size != 2 && neighborsWithForcedConnection.size != 2) continue
                    val directions = if (neighborsWithForcedConnection.size == 2)
                            neighborsWithForcedConnection.map { it - point }.toSet()
                        else
                            neighbours.map { it - point }.toSet()
                    val tile = listOf(Tiles.VERTICAL_TRACE, Tiles.HORIZONTAL_TRACE, Tiles.BOTTOM_LEFT_OUTER_CORNER_TRACE, Tiles.BOTTOM_RIGHT_OUTER_CORNER_TRACE, Tiles.TOP_LEFT_OUTER_CORNER_TRACE, Tiles.TOP_RIGHT_OUTER_CORNER_TRACE)
                        .firstOrNull { it.connectsToDirection == directions } ?: continue
                    mainboard[point] = tile
                    found = true
                }
            }
            if (!found) break
        }
        return mainboard.estimatedPrintTime
    }

    override fun part2(input: InputRepresentation): Any {
        val mainboard = Mainboard(input.lines.toMutableList())
        mainboard.deduce()
        return mainboard.cost()
    }
}

fun main() = Day09.run()
