package year2026

import adventday.AdventDay
import adventday.InputRepresentation

object Day05 : AdventDay(2026, 5, "Rhythmic Factory") {
    private sealed interface Button : (Long) -> Long {
        data class NumberButton(val number: Long) : Button {
            override fun invoke(x: Long) = x * 10 + number
        }
        data object OctalButton : Button {
            override fun invoke(p1: Long): Long = p1.toString(8).toLong()
        }
        data object BackspaceButton : Button {
            override fun invoke(p1: Long): Long = p1 / 10
        }
        data class MultiplyButton(val amount: Long) : Button {
            override fun invoke(p1: Long) = p1 * amount
        }
        data class DivideButton(val amount: Long) : Button {
            override fun invoke(p1: Long) = p1 / amount
        }
        data class ReplaceButton(val toReplace: Long, val replacement: Long) : Button {
            override fun invoke(p1: Long) = "$p1".replace("$toReplace", "$replacement").toLong()
        }
        companion object {
            fun parse(input: String): Button = when {
                input.startsWith("*") -> MultiplyButton(input.drop(1).toLong())
                input.startsWith("/") -> DivideButton(input.drop(1).toLong())
                input == "oct" -> OctalButton
                input.contains("->") -> input.split("->").let { [a, b] ->
                    ReplaceButton(a.toLong(), b.toLong())
                }
                input == "bksp" -> BackspaceButton
                else -> NumberButton(input.toLong())
            }
        }
    }

    private fun InputRepresentation.parseButtons(): List<Button> = text
        .split(' ')
        .map { Button.parse(it.split("[", "]")[1]) }

    private fun List<Button>.pressAllButtonsOnAllNumbersWith0AsStart() = generateSequence(setOf(0L)) { oldSet ->
        oldSet + this.flatMap { button ->
            oldSet.map { oldValue ->
                val newValue = button(oldValue)
                if (newValue < 10_000)
                    newValue
                else
                    0
            }
        }
    }

    override fun part1(input: InputRepresentation): Long = input
        .parseButtons()
        .pressAllButtonsOnAllNumbersWith0AsStart()
        // count initial as button press
        .take(4)
        .last()
        .sum()

    override fun part2(input: InputRepresentation): Long = input
        .parseButtons()
        .pressAllButtonsOnAllNumbersWith0AsStart()
        .zipWithNext()
        // if two consecutive button presses result in same numbers we found all reachable numbers
        .first { [a, b] -> a == b }
        .first.sum()
}

fun main() = Day05.run()