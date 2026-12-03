package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation

object Day03 : AdventDay(2026, 3, "Foggy Forest") {
    private operator fun InputRepresentation.contains(point: Point2D) = this.lines
        .getOrNull(point.y.toInt())
        ?.getOrNull(point.x.toInt()) == '#'

    private fun Point2D.asNormalizedSquare(other: Point2D): Set<Point2D> = when {
        this == other -> error("points have to different")
        else -> {
            val (dx, dy) = other - this
            val offset = Point2D(-dy, dx)
            setOf(this, other, this + offset, other + offset)
        }
    }

    override fun part1(input: InputRepresentation): Long = sequence {
        val maxY = input.lines.size - 1
        val maxX = input.lines.first().length - 1
        for (x in 0..maxX) {
            for (y in 0..maxY) {
                if (Point2D(x, y) in input) {
                    for (x2 in x + 1..maxX) {
                        val sideLength = x2 - x
                        val upperRight = Point2D(x2, y)
                        val downLeft = Point2D(x, y + sideLength)
                        val upperLeft = Point2D(x2, y + sideLength)
                        if (upperRight in input && downLeft in input && upperLeft in input) {
                            yield(1L)
                        }
                    }
                }
            }
        }
    }.sum()

    override fun part2(input: InputRepresentation): Long = sequence {
        val maxY = input.lines.size - 1
        val maxX = input.lines.first().length - 1
        for (x in 0..maxX) {
            for (y in 0..maxY) {
                val p1 = Point2D(x, y)
                if (p1 !in input) continue
                for (x2 in 0..maxX) {
                    for (y2 in 0..maxY) {
                        val p2 = Point2D(x2, y2)
                        if (p2 !in input || p1 == p2) continue
                        if (p1.asNormalizedSquare(p2).all { it in input }) {
                            yield(1L)
                        }
                    }
                }
            }
        }
        // we count each square with each corner so / 4
    }.sum() / 4
}

fun main() = Day03.run()