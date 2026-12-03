package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import kotlin.math.absoluteValue

object Day03 : AdventDay(2026, 3, "Foggy Forest") {
    private operator fun Point2D.div(i: Int) = Point2D(x / i, y / i)
    private fun Point2D.euclideanDistanceSquare(other: Point2D): Long =
        (other.x - x) * (other.x - x) + (other.y - y) * (other.y - y)
    private fun Set<Point2D>.isSquare(): Boolean {
        if (size != 4) return false
        val (p1, p2, p3, p4) = this.sortedBy { it.x }
        val d2 = p1.euclideanDistanceSquare(p2)
        val d3 = p1.euclideanDistanceSquare(p3)
        val d4 = p1.euclideanDistanceSquare(p4)
        return when {
            d2 == d3 && 2 * d2 == d4 -> {
                val d = p2.euclideanDistanceSquare(p4)
                d == p3.euclideanDistanceSquare(p4) && d == d2
            }
            d3 == d4 && 2 * d3 == d2 -> {
                val d = p2.euclideanDistanceSquare(p3)
                d == p2.euclideanDistanceSquare(p4) && d == d3
            }
            d2 == d4 && 2 * d2 == d3 -> {
                val d = p2.euclideanDistanceSquare(p3)
                d == p3.euclideanDistanceSquare(p4) && d == d2
            }
            else -> false
        }
    }

    private fun Point2D.toSquares(other: Point2D): Set<Set<Point2D>> = when {
        this == other -> emptySet()
        else -> {
            val (a, b) = this - other
            val minusBA = Point2D(-b, a)
            val bMinusA = Point2D(b, -a)
            val result = mutableSetOf(
                setOf(this, other, this + minusBA, other + minusBA),
                setOf(this, other, this + bMinusA, other + bMinusA),
            )
            if (a.absoluteValue % 2 == b.absoluteValue % 2) {
                val middle = (this + other)/2
                result += setOf(this, other, middle + Point2D(-b/2, a/2), middle - Point2D(-b/2, a/2))
            }
            result.filter { it.isSquare() }.toSet()
        }
    }

    override fun part1(input: InputRepresentation): Long =
        input.asCharMap { it == '#'}.let {
            val maxY = it.maxOf { p -> p.key.y }
            val maxX = it.maxOf { p -> p.key.x }
            var result = 0L
            for (x in 0..maxX) {
                for (y in 0..maxY) {
                    if (Point2D(x, y) in it) {
                        for (x2 in x+1..maxX) {
                            val sideLength = x2 - x
                            val upperRight = Point2D(x2, y)
                            val downLeft = Point2D(x, y + sideLength)
                            val upperLeft = Point2D(x2, y + sideLength)
                            if (upperRight in it && downLeft in it && upperLeft in it) {
                                result++
                            }
                        }
                    }
                }
            }
            result
        }

    override fun part2(input: InputRepresentation): Long =
        input.asCharMap { it == '#'}.keys.let { map ->
            val list = map.toList()
            val foundSquares = mutableSetOf<Set<Point2D>>()
            for (p1 in list) {
                for (p2 in list.subList(list.indexOf(p1) + 1, list.size)) {
                    p1.toSquares(p2).forEach { square ->
                        if (square.all { it in map }) {
                            foundSquares += square
                        }
                    }
                }
            }
            foundSquares.size.toLong()
        }
}

fun main() = Day03.run()