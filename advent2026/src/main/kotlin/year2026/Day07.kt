package year2026

import NotYetImplemented
import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import helper.numbers.toAllLongs

object Day07 : AdventDay(2026, 7, "Lava Flows") {
    private operator fun Point2D.div(other: Long) = Point2D(x / other, y / other)
    private sealed interface Instruction {
        val location: String
        val dependentOn: List<String>
        data class Exactly(override val location: String, val position: Point2D) : Instruction {
            override val dependentOn: List<String> = emptyList()
        }
        data class OffsetFrom(override val location: String, val offset: Point2D, val fromLocation: String) : Instruction {
            override val dependentOn: List<String>
                get() = listOf(fromLocation)
        }
        data class Between(override val location: String, val a: String, val b: String) : Instruction {
            override val dependentOn: List<String>
                get() = listOf(a, b)
        }

        companion object {
            fun parse(input: String): Instruction =
                when {
                " is at " in input -> input.split(" is at ")
                    .let { (a, b) -> Exactly(
                        a,
                        b.split(",")
                            .let { Point2D(it[0].toLong(), it[1].toLong()) }
                    ) }
                " is between " in input -> input.split(" is between ").let { (a, b) ->
                    b.split(" and ").let { (b, c) -> Between(a, b, c) }
                }
                " is " in input -> input.split(" is ").let { (location, rest) ->
                    val (x, y) = rest.toAllLongs().toList()
                    OffsetFrom(location, Point2D(x, y), rest.split(" from ")[1])
                }
                else -> error("Unknown instruction: $input")
            }
        }
    }

    override fun part1(input: InputRepresentation): Point2D {
        val instructions: MutableMap<String, Instruction> = input.lines.map(Instruction.Companion::parse)
            .groupBy { it.location }
            .mapValues { it.value.first() }
            .toMutableMap()
        val finished = instructions.entries.filter { it.value is Instruction.Exactly }.map { it.key }.toMutableSet()
        while (instructions.any { it.key !in finished }) {
            val instructionToResolve = instructions.entries.first { it.key !in finished && it.value.dependentOn.all { it in finished } }
                .value
            when (instructionToResolve) {
                is Instruction.OffsetFrom -> {
                    val fromInstruction = instructions[instructionToResolve.fromLocation]
                    val positionOfFrom = (fromInstruction as Instruction.Exactly).position
                    val newInstruction = Instruction.Exactly(
                        instructionToResolve.location,
                        instructionToResolve.offset + positionOfFrom)
                    instructions[instructionToResolve.location] = newInstruction
                }
                is Instruction.Between -> {
                    val newPoint = instructionToResolve.dependentOn.map { (instructions[it] as Instruction.Exactly).position }
                        .reduce(Point2D::plus) / 2
                    instructions[instructionToResolve.location] = Instruction.Exactly(instructionToResolve.location, newPoint)
                }
                else -> error("Unknown instruction: $instructionToResolve")
            }
            finished += instructionToResolve.location
            if ("SHOVEL" in finished) {
                break
            }
        }
        return (instructions["SHOVEL"] as Instruction.Exactly).position
    }

    override fun part1DisplayModification(part1Output: Any): String =
        (part1Output as? Point2D)?.let { (x, y) -> "$x,$y" } ?: error("Unknown point: $part1Output")

    override fun part2(input: InputRepresentation): Any =
        NotYetImplemented
}

fun main() = Day07.run()
