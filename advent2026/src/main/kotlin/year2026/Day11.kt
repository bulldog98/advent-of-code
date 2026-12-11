package year2026

import NotYetImplemented
import adventday.AdventDay
import adventday.InputRepresentation
import helper.numbers.toAllLongs

object Day11 : AdventDay(2026, 11, "Sprawling Warehouse") {
    private const val PI_ID = 2026L

    sealed interface Instruction : (Long) -> Long {
        data class Add(val x: Long): Instruction {
            override fun invoke(acc: Long): Long = acc + x
        }
        data class SubFrom(val x: Long): Instruction {
            override fun invoke(acc: Long): Long = x - acc
        }
        data class ConditionalLessThan(val y: Long, val instruction: Instruction): Instruction {
            override fun invoke(acc: Long): Long = if (acc < y) instruction(acc) else acc
        }
        data class ConditionalGreaterThan(val y: Long, val instruction: Instruction): Instruction {
            override fun invoke(acc: Long): Long = if (acc > y) instruction(acc) else acc
        }
        companion object {
            fun parse(input: String): Instruction = when {
                "if" in input && "<" in input -> input.split(" if ").let { [first, second] ->
                    ConditionalLessThan(second.split(" < ")[1].toLong(), parse(first))
                }
                "if" in input && ">" in input -> input.split(" if ").let { [first, second] ->
                    ConditionalGreaterThan(second.split(" > ")[1].toLong(), parse(first))
                }
                "- acc" in input -> SubFrom(input.toAllLongs().first())
                "acc +" in input -> Add(input.toAllLongs().first())
                else -> error("Unknown operation: $input")
            }
        }
    }

    override fun part1(input: InputRepresentation): Long = input
        .lines
        .map(Instruction::parse)
        .fold(PI_ID) { acc, instruction -> instruction(acc) }

    override fun part2(input: InputRepresentation): Any =
        NotYetImplemented
}

fun main() = Day11.run()