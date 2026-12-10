package year2026

import NotYetImplemented
import adventday.AdventDay
import adventday.InputRepresentation
import graph.AdjacencyListGraph
import graph.dijkstra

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

    override fun part1(input: InputRepresentation): Long = input.sections.fold(1L) { acc, section ->
        val theMap = section.asCharMap { true }
        val graph = AdjacencyListGraph(theMap.keys) { point ->
            point.cardinalNeighbors.filter { theMap[it] != '#' && theMap[it] != null }
        }
        val starts = theMap.entries.filter { it.value == '@' }.map { it.key }
        val shelters = theMap.entries.filter { it.value == 'S' }.map { it.key }
        val startsWithDistance = starts.map { start ->
            val [distance] = graph.dijkstra(start) { _, _ -> 1 }
            start to distance
        }
        val everyStartToNearestShelter = startsWithDistance.map {
            val [_, dist] = it
            val nearest = shelters.minBy { dist(it) ?: Long.MAX_VALUE }
            val distance = dist(nearest) ?: error("dist($nearest) is null")
            it.first to nearest to distance
        }
        assert(everyStartToNearestShelter.map { it.first.second }.distinct().size == shelters.size) { "algo does not work" }
        val distance = everyStartToNearestShelter.sumOf { it.second }
        distance * acc
    }

    override fun part2(input: InputRepresentation): Any =
        NotYetImplemented
}

fun main() = Day10.run()