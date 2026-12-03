package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import kotlin.math.absoluteValue

object Day03 : AdventDay(2026, 3, "Foggy Forest") {
    private operator fun Point2D.div(i: Int) = Point2D(x / i, y / i)

    private operator fun InputRepresentation.contains(point: Point2D) = this.lines
        .getOrNull(point.y.toInt())
        ?.getOrNull(point.x.toInt()) == '#'

    private fun Point2D.toSquares(other: Point2D): Sequence<Set<Point2D>> = when {
        this == other -> emptySequence()
        else -> sequence {
            val (a, b) = this@toSquares - other
            val minusBA = Point2D(-b, a)
            val bMinusA = Point2D(b, -a)
            val leftRotated = setOf(this@toSquares, other, this@toSquares + minusBA, other + minusBA)
            val rightRotated = setOf(this@toSquares, other, this@toSquares + bMinusA, other + bMinusA)
            yield(leftRotated)
            yield(rightRotated)
            if (a.absoluteValue % 2 == b.absoluteValue % 2 && b.absoluteValue % 2 == 0L) {
                val middle = (this@toSquares + other) / 2
                yield(setOf(this@toSquares, other, middle + Point2D(-b / 2, a / 2), middle - Point2D(-b / 2, a / 2)))
            }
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
                if (p1 in input) {
                    for (x2 in x..maxX) {
                        for (y2 in y..maxY) {
                            val p2 = Point2D(x2, y2)
                            if (p1 != p2 && p2 in input) {
                                yieldAll(p1.toSquares(p2).map { 1L })
                            }
                        }
                    }
                }
            }
        }
    }.sum()
}

fun main() = Day03.run()