package year2026

import NotYetImplemented
import adventday.AdventDay
import adventday.InputRepresentation
import graph.AdjacencyListGraph
import graph.dijkstra
import helper.numbers.toAllLongs

object Day06 : AdventDay(2026, 6, "Obscured Airfield") {
    override fun part1(input: InputRepresentation): Long {
        val nodes = input.text.replace("-", " ").toAllLongs().toSet()
        val connections = input.lines.map {
            val (a, b) = it.split("-")
            a.toLong() to b.toAllLongs().toSet()
        }
        val graph = AdjacencyListGraph(nodes) { v ->
            connections.flatMap { (a, b) ->
                when (v) {
                    a -> b
                    in b -> listOf(a)
                    else -> emptyList()
                }
            }
        }
        val edges = nodes.filter { graph.neighborsOf(it).size == 2 }
        val (distanceFromFirstEdge) = graph.dijkstra(edges.first()) { _, _ -> 1L }
        val distanceFromMiddleToEdge = (distanceFromFirstEdge(edges[1]) ?: error("cannot happen")) / 2
        val potentialNodes = nodes.filter { graph.neighborsOf(it).size == 4 && distanceFromFirstEdge(it) == distanceFromMiddleToEdge }
        val (distanceFromSecondEdge) = graph.dijkstra(edges[1]) { _, _ -> 1L }
        val (distanceFromThirdEdge) = graph.dijkstra(edges[2]) { _, _ -> 1L }
        val (distanceFromFourthEdge) = graph.dijkstra(edges[3]) { _, _ -> 1L }
        return potentialNodes.first {
            distanceFromSecondEdge(it) == distanceFromThirdEdge(it) &&
            distanceFromFourthEdge(it) == distanceFromSecondEdge(it) &&
            distanceFromFourthEdge(it) == distanceFromMiddleToEdge
        }
    }

    override fun part2(input: InputRepresentation): Any =
        NotYetImplemented
}

fun main() = Day06.run()
