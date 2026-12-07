package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import year2026.day07.Instruction
import year2026.day07.InstructionSolver

object Day07 : AdventDay(2026, 7, "Lava Flows") {
    private operator fun Point2D.div(other: Long) = Point2D(x / other, y / other)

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

    override fun part2(input: InputRepresentation): Point2D = InstructionSolver(input)
        .positionOf("X")

    override fun part2DisplayModification(part2Output: Any): String =
        (part2Output as? Point2D)?.let { (x, y) -> "$x,$y" } ?: error("Unknown point: $part2Output")
}

fun main() = Day07.run()
