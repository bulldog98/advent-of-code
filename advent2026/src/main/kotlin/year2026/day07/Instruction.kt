package year2026.day07

import Point2D
import helper.numbers.toAllLongs

sealed interface Instruction {
    val location: String
    val dependentOn: List<String>
    data class Exactly(override val location: String, val position: Point2D) : Instruction {
        override val dependentOn: List<String> = emptyList()
    }
    data class OffsetFrom(override val location: String, val offset: Point2D, val fromLocation: String) : Instruction {
        override val dependentOn: List<String>
            get() = listOf(fromLocation)
    }
    data class Between(override val location: String, val left: String, val right: String) : Instruction {
        override val dependentOn: List<String>
            get() = listOf(left, right)
    }

    companion object {
        fun parse(input: String): Instruction =
            when {
                " is at " in input -> input.split(" is at ")
                    .let { [a, b] -> Exactly(
                        a,
                        b.split(",")
                            .let { Point2D(it[0].toLong(), it[1].toLong()) }
                    ) }
                " is between " in input -> input.split(" is between ").let { [a, b] ->
                    b.split(" and ").let { [b, c] -> Between(a, b, c) }
                }
                " is " in input -> input.split(" is ").let { [location, rest] ->
                    val [x, y] = rest.toAllLongs().toList()
                    OffsetFrom(location, Point2D(x, y), rest.split(" from ")[1])
                }
                else -> error("Unknown instruction: $input")
            }
    }
}