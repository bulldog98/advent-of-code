package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import graph.AdjacencyListGraph
import graph.dijkstra
import priorityqueue.PriorityQueue

object Day10 : AdventDay(2026, 10, "Icy Expanse") {
    fun <T, R> List<T>.crossProduct(other: List<R>): Sequence<List<Pair<T, R>>> {
        assert(this.size == other.size) { "lists must have same size ${other.size}" }
        return when (other.size) {
            0 -> emptySequence()
            1 -> sequenceOf(listOf(this.first() to other.first()))
            else ->  sequence {
                val chosenInOther = other.first()
                for (chosenFromThis in this@crossProduct) {
                    val pairing = chosenFromThis to chosenInOther
                    (this@crossProduct - chosenFromThis).crossProduct(other - chosenInOther).forEach {
                        val subPairing = it.toList() + pairing
                        yield(subPairing)
                    }
                }
            }
        }
    }

    private data class Info(val currentPoint: Point2D, val shelterToReach: Point2D, val originalDistance: Long, val distanceFromShelter: (Point2D) -> Long?) {
        val isOnShelter: Boolean
            get() = shelterToReach == currentPoint
        val currentDistance: Long
            get() = distanceFromShelter(currentPoint) ?: 0
    }

    private data class Infos(val infos: List<Info>, val movesDone: Long = 1L) : Comparable<Infos> {
        val minimumPossibleMovesNeeded: Long = movesDone + infos.maxOf { it.currentDistance }
        val positions: Set<Point2D>
            get() = infos.map { it.currentPoint }.toSet()

        override fun compareTo(other: Infos): Int =
            minimumPossibleMovesNeeded.compareTo(other.minimumPossibleMovesNeeded)
    }

    private fun Map<Point2D, Char>.toInfos(): List<Info> {
        val graph = AdjacencyListGraph(this.keys) { point ->
            point.cardinalNeighbors.filter { this[it] != '#' && this[it] != null }
        }
        val starts = this.entries.filter { it.value == '@' }.map { it.key }
        val shelters = this.entries.filter { it.value == 'S' }.map { it.key }
        val startsWithDistance = starts.map { start ->
            val [distance] = graph.dijkstra(start) { _, _ -> 1 }
            start to distance
        }
        val everyStartToNearestShelter = startsWithDistance.map { (val first, val dist = second) ->
            val nearest = shelters.minBy { dist(it) ?: Long.MAX_VALUE }
            val distance = dist(nearest) ?: error("dist($nearest) is null")
            val [distanceFromShelter] = graph.dijkstra(nearest) { _, _ -> 1 }
            Info(first, nearest,  distance, distanceFromShelter)
        }
        assert(everyStartToNearestShelter.map { it.shelterToReach }.distinct().size == shelters.size) { "algo does not work" }
        return everyStartToNearestShelter
    }

    override fun part1(input: InputRepresentation): Long = input.sections.fold(1L) { acc, section ->
        acc * section.asCharMap { true }.toInfos().sumOf { it.originalDistance }
    }

    override fun part2(input: InputRepresentation): Long = input.sections.fold(1L) { acc, section ->
        val theMap = section.asCharMap { true }
        val infos = Infos(theMap.toInfos())
        val seenPositions = mutableMapOf<Set<Point2D>, Long>()
        val priorityQueue = PriorityQueue(mutableSetOf(infos)) { info -> info.minimumPossibleMovesNeeded }
        var candidate: Infos? = null
        while (priorityQueue.isNotEmpty()) {
            val currentStep = priorityQueue.removeFirst()
            if (candidate != null && candidate.minimumPossibleMovesNeeded <= currentStep.minimumPossibleMovesNeeded) {
                continue
            }
            if (currentStep.positions in seenPositions && seenPositions[currentStep.positions]!! <= currentStep.movesDone) {
                continue
            }
            seenPositions[currentStep.positions] = currentStep.movesDone
            if (currentStep.minimumPossibleMovesNeeded == currentStep.movesDone) {
                if (currentStep.minimumPossibleMovesNeeded <= (candidate?.minimumPossibleMovesNeeded ?: Long.MAX_VALUE)) {
                    candidate = currentStep
                    continue
                }
                continue
            }
            val nextSteps = listOf(Point2D.UP, Point2D.DOWN, Point2D.LEFT, Point2D.RIGHT).map { direction ->
                val possibleNextStep = currentStep.infos.map { info ->
                    val nextPosition = info.currentPoint + direction
                    if (theMap[nextPosition] == '#')
                        info
                    else
                        info.copy(currentPoint = nextPosition)
                }
                currentStep.copy(infos = possibleNextStep, movesDone = currentStep.movesDone + 1)
            }.filter { possibleNextStep ->
                val didAMove = possibleNextStep.positions != currentStep.positions
                val positionWasNotAlreadyReachedInFewerMoves = possibleNextStep.positions !in seenPositions || seenPositions[possibleNextStep.positions]!! > possibleNextStep.movesDone
                val theoreticalMinimumMovesIsWorseThanExistingUpperBound = candidate == null || possibleNextStep.minimumPossibleMovesNeeded >= candidate.minimumPossibleMovesNeeded
                didAMove && positionWasNotAlreadyReachedInFewerMoves && theoreticalMinimumMovesIsWorseThanExistingUpperBound
            }
            priorityQueue.addAll(nextSteps)
        }
        val distance = candidate?.minimumPossibleMovesNeeded ?: error("not found")
        (distance - 1) * acc
    }
}

fun main() = Day10.run()