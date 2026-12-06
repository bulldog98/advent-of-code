package year2026

import Point2D
import adventday.AdventDay
import adventday.InputRepresentation
import graph.AdjacencyListGraph
import graph.dijkstra
import helper.numbers.toAllLongs

class Day06(
    val idOfPointSearchForPart2: Long,
    val pointForId1: Point2D,
    val pointForId2: Point2D,
    val pointForId3: Point2D,
) : AdventDay(2026, 6, "Obscured Airfield") {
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

    override fun part2(input: InputRepresentation): Point2D {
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
        val (distanceFromOne, wayReconstructionOne) = graph.dijkstra(1) { _, _ -> 1L }
        val (distanceFromTwo, wayReconstructionTwo) = graph.dijkstra(2) { _, _ -> 1L }
        val (distanceFromThree, wayReconstructionThree) = graph.dijkstra(3) { _, _ -> 1L }
        val pointMostDistanceFromTwoOthers = listOf(
            pointForId1 to 1L,
            pointForId2 to 2L,
            pointForId3 to 3L).maxBy { (_, it) ->
            (distanceFromOne(it) ?: 0L) +
                (distanceFromTwo(it) ?: 0L) +
                (distanceFromThree(it) ?: 0L)
        }

        val reconstruction = when (pointMostDistanceFromTwoOthers.second) {
            1L -> wayReconstructionOne
            2L -> wayReconstructionTwo
            else -> wayReconstructionThree
        }
        fun findAllPotentialPointsFor(idOfPoint: Long): Set<Point2D> {
            val wayFromP1 = generateSequence(idOfPoint) { reconstruction(it) }
                .toList().reversed()
            var positions = setOf(pointMostDistanceFromTwoOthers.first)
            for (nodeId in wayFromP1.drop(1)) {
                val distToId1 = distanceFromOne(nodeId)
                val distToId2 = distanceFromTwo(nodeId)
                val distToId3 = distanceFromThree(nodeId)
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
        val edgesWithPotentialPositions = nodes.filter { graph.neighborsOf(it).size == 2 }
            .map { it to findAllPotentialPointsFor(it) }
        val determinedEdges = edgesWithPotentialPositions.filter { it.second.size == 1 }
        if (determinedEdges.any { it.first == idOfPointSearchForPart2 }) {
            return determinedEdges.single { it.first == idOfPointSearchForPart2 }.second.first()
        }
        val (mostRestrictedEdge, edgePositions) = edgesWithPotentialPositions.minBy { it.second.size }
        val (distanceFromMostRestrictedEdge) = graph.dijkstra(mostRestrictedEdge) { _, _ -> 1L }

        return positions.single { p ->
            edgePositions.any { it.manhattanDistance(p) == distanceFromMostRestrictedEdge(idOfPointSearchForPart2) }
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
