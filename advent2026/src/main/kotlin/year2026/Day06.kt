package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import graph.AdjacencyListGraph
import graph.Graph
import graph.dijkstra
import helper.numbers.toAllLongs

@OptIn(ExperimentalStdlibApi::class)
class Day06(
    val idOfPointSearchForPart2: Long,
    val pointForId1: Point2D,
    val pointForId2: Point2D,
    val pointForId3: Point2D,
) : AdventDay(2026, 6, "Obscured Airfield") {
    // we assume a connected graph, so no separate sub graphs not connected with rest
    private inner class GraphDataWithDistancesMemoized(val graph: Graph<Long>) {
        private val memoization = mutableMapOf<Long, Pair<(Long) -> Long?, (Long) -> Long?>>()
        val edges by lazy { graph.nodes.filter { graph.neighborsOf(it).size == 2 } }
        val fullyConnectedNodes by lazy { graph.nodes.filter { graph.neighborsOf(it).size == 4 } }
        val pointMostDistanceFromTwoOthers by lazy {
            listOf(
                pointForId1 to 1L,
                pointForId2 to 2L,
                pointForId3 to 3L).maxBy { [_, it] ->
                listOfNotNull(stepsFromTo(1L, it), stepsFromTo(2L, it), stepsFromTo(3L, it))
                    .sum()
            }
        }
        val reconstruction by lazy { reconstructionFrom(pointMostDistanceFromTwoOthers.second) }

        fun stepsFromTo(from: Long, to: Long): Long? {
            val [distance] = memoization.getOrPutIfMissing(from) { graph.dijkstra(from) { _, _ -> 1 } }
            return distance(to)
        }
        fun reconstructionFrom(from: Long): (Long) -> Long? = memoization
            .getOrPutIfMissing(from) { graph.dijkstra(from) { _, _ -> 1 } }
            .second
    }

    private fun parseRawGraph(input: InputRepresentation): Graph<Long> {
        val nodes = input.text.replace("-", " ").toAllLongs().toSet()
        val connections = input.lines.map {
            val [a, b] = it.split("-")
            a.toLong() to b.toAllLongs().toSet()
        }
        return AdjacencyListGraph(nodes) { v ->
            connections.flatMap { [a, b] ->
                when (v) {
                    a -> b
                    in b -> listOf(a)
                    else -> emptyList()
                }
            }
        }
    }

    private fun parse(input: InputRepresentation) = GraphDataWithDistancesMemoized(
        parseRawGraph(input)
    )

    override fun part1(input: InputRepresentation): Long = with(parse(input)) {
        val distanceFromMiddleToEdge = (stepsFromTo(edges.first(), edges[1]) ?: error("can not happen")) / 2
        val potentialNodes = fullyConnectedNodes.filter { stepsFromTo(edges.first() ,it) == distanceFromMiddleToEdge }
        return potentialNodes.first {
            edges.drop(1).all { e -> stepsFromTo(e, it) == distanceFromMiddleToEdge }
        }
    }

    override fun part2(input: InputRepresentation): Point2D = with(parse(input)) {
        fun findAllPotentialPointsFor(idOfPoint: Long): Set<Point2D> {
            val wayFromPoint = generateSequence(idOfPoint) { reconstruction(it) }
                .toList().reversed()
            var positions = setOf(pointMostDistanceFromTwoOthers.first)
            for (nodeId in wayFromPoint.drop(1)) {
                val distToId1 = stepsFromTo(1, nodeId)
                val distToId2 = stepsFromTo(2, nodeId)
                val distToId3 = stepsFromTo(3, nodeId)
                positions = positions.flatMap{ position ->
                    position.cardinalNeighbors.filter {
                        it.manhattanDistance(pointForId1) == distToId1 &&
                            it.manhattanDistance(pointForId2) == distToId2 &&
                            it.manhattanDistance(pointForId3) == distToId3
                    }
                }.toSet()
            }
            return positions
        }
        val positions = findAllPotentialPointsFor(idOfPointSearchForPart2)
        val edgesWithPotentialPositions = edges
            .map { it to findAllPotentialPointsFor(it) }
        val determinedEdges = edgesWithPotentialPositions.filter { it.second.size == 1 }
        if (determinedEdges.any { it.first == idOfPointSearchForPart2 }) {
            return determinedEdges.single { it.first == idOfPointSearchForPart2 }.second.first()
        }
        val [mostRestrictedEdge, edgePositions] = edgesWithPotentialPositions.minBy { it.second.size }

        return positions.single { p ->
            edgePositions.any { it.manhattanDistance(p) == stepsFromTo(mostRestrictedEdge, idOfPointSearchForPart2) }
        }
    }

    override fun part2DisplayModification(part2Output: Any): String =
        (part2Output as? Point2D)?.let { (a, b) -> "$a,$b" } ?: error("cannot happen")
}

fun main() = Day06(
    2026,
    Point2D(47,30),
    Point2D(29,59),
    Point2D(56,35),
).run()
