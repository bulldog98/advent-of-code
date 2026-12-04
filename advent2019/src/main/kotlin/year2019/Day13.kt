package year2019

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import year2019.computer.IntComputer
import kotlin.math.sign

object Day13 : AdventDay(2019, 13, "Care Package") {
    object Screen {
        private val pixels = mutableMapOf<Point2D, Long>()
        private val rememberedInstructions = mutableListOf<Long>()

        fun addInstruction(instruction: Long) {
            rememberedInstructions += instruction
            if (rememberedInstructions.size == 3) {
                val (x, y, tileId) = rememberedInstructions
                val point = Point2D(x, y)
                pixels[point] = tileId
                rememberedInstructions.clear()
            }
        }

        val score: Long
            get() = pixels[Point2D(-1, 0)] ?: 0

        override fun toString(): String {
            val maxX = pixels.keys.maxOf { it.x }
            val maxY = pixels.keys.maxOf { it.y }
            return "Score: $score\n" + (0L..maxY).joinToString("\n") { y ->
                (0L..maxX).joinToString("") { x ->
                    when (val tileId = pixels[Point2D(x, y)]) {
                        0L -> "."
                        1L -> "x"
                        2L -> "#"
                        3L -> "_"
                        4L -> "o"
                        else -> error("no tile id $tileId")
                    }
                }
            }
        }

        val paddlePosition: Point2D
            get() = pixels.entries.first {
                it.value == 3L
            }.key

        val ballPosition: Point2D
            get() = pixels.entries.first {
                it.value == 4L
            }.key
    }

    override fun part1(input: InputRepresentation): Long {
        val output = mutableListOf<Long>()
        IntComputer.parse(input, output::add)
            .simulateUntilHalt()
        return output.chunked(3).count { (_, _, tileId) ->
            tileId == 2L
        }.toLong()
    }

    override fun part2(input: InputRepresentation): Long {
        val computer = IntComputer.parse(input, Screen::addInstruction) {
            // println(Screen)
            // idea is to keep the paddle under the ball
            val ball = Screen.ballPosition
            val paddle = Screen.paddlePosition
            (ball.x - paddle.x).sign.toLong()
        }
        computer[0] = 2
        computer.simulateUntilHalt()
        return Screen.score
    }
}

fun main() = Day13.run()
