package adventday

import kotlin.time.measureTimedValue

abstract class AdventDay(val year: Int, val day: Int, val title: String) {
    private val inputFiles: InputFiles = InputFiles(year, day)

    abstract fun part1(input: InputRepresentation) : Any
    abstract fun part2(input: InputRepresentation) : Any
    fun run() {
        println("--- AoC $year, Day $day: $title ---\n")
        measureTimedValue { part1(inputFiles.inputFile) }.let { (value, duration) ->
            println("Part 1 solution: ${part1DisplayModification(value)} took $duration")
        }
        measureTimedValue { part2(inputFiles.inputFile) }.let { (value, duration) ->
            println("Part 2 solution: ${part2DisplayModification(value)} took $duration")
        }
    }

    open fun part1DisplayModification(part1Output: Any): Any = part1Output
    open fun part2DisplayModification(part2Output: Any): Any = part2Output

    fun testPart1(exampleSuffix: String = "test") = part1(inputFiles.getFileWithSuffix(exampleSuffix))
    fun testPart2(exampleSuffix: String = "test") = part2(inputFiles.getFileWithSuffix(exampleSuffix))
}