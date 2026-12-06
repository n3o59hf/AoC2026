package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.readResourceLines

fun day06(): Day<*, *> = Day(parseInput(readResourceLines("day06.txt")), ::t1, ::t2)

private fun parseInput(input: List<String>): LightMap {
    val map = LightMap()
    for (line in input) {
        val (id, connections) = line.split("-")
        val first = id.toInt()
        connections.split(",").forEach { second ->
            map.addLightConnection(first, second.toInt())
        }
    }
    return map
}

private data class Node(val id: Int) {
    val connections = mutableSetOf<Int>()
    val corner: Boolean
        get() = connections.size == 2
}

private class LightMap {
    val nodes = mutableMapOf<Int, Node>()


    fun addLightConnection(a: Int, b: Int) {
        val aNode = nodes.getOrPut(a) { Node(a) }
        val bNode = nodes.getOrPut(b) { Node(b) }
        aNode.connections.add(b)
        bNode.connections.add(a)
    }

    fun distance(i: Int, j: Int): Int {
        val visited = mutableSetOf(nodes[i]!!)
        val newNodes = visited.toMutableSet()
        var distance = 0
        while (newNodes.isNotEmpty()) {
            val newVisited = newNodes.flatMap { it.connections }.toSet().map { nodes[it]!! }
            distance++
            newNodes.clear()
            newVisited.forEach {
                if (it.id == j) return distance
                if (visited.add(it)) newNodes.add(it)
            }
        }
        error("No path found")
    }
}


private fun t1(input: LightMap): Int {
    val visited = input.nodes.values.filter { it.connections.size == 2 }.toMutableSet()
    val newNodes = visited.toMutableSet()
    while (newNodes.size > 1) {
        val newVisited = newNodes.flatMap { it.connections }.toSet().map { input.nodes[it]!! }
        newNodes.clear()
        newVisited.forEach {
            if (visited.add(it)) newNodes.add(it)
        }
    }


    return newNodes.first().id
}

private val p1 = 47 to 30
private val p2 = 29 to 59
private val p3 = 56 to 35

private fun t2(input: LightMap): String {
    val corners = input.nodes.values.filter { it.corner }
    val edgeLength =
        minOf(input.distance(corners.first().id, corners.last().id), input.distance(corners.first().id, corners[2].id))

    fun possibleCoordinates(id: Int, p: Pair<Int, Int>): Set<Pair<Int, Int>> {
        val distance = input.distance(2026, id)
        val result = mutableSetOf<Pair<Int, Int>>()
        for (i in 0..minOf(distance, edgeLength)) {
            val j = distance - i
            result.add(Pair(p.first + i, p.second + j))
            result.add(Pair(p.first - i, p.second + j))
            result.add(Pair(p.first + i, p.second - j))
            result.add(Pair(p.first - i, p.second - j))
        }
        return result
    }

    val coordinateCandidates =
        possibleCoordinates(1, p1).intersect(possibleCoordinates(2, p2)).intersect(possibleCoordinates(3, p3))

    val minCorner = corners.single { c ->
        val s1 = (p1.first + p1.second) - input.distance(1, c.id)
        val s2 = (p2.first + p2.second) - input.distance(2, c.id)
        val s3 = (p3.first + p3.second) - input.distance(3, c.id)
        s1 == s2 && s2 == s3
    }

    val xMinPlusYMin = (p1.first + p1.second) - input.distance(1, minCorner.id)
    val d2026ToBL = input.distance(2026, minCorner.id)

    val answer = coordinateCandidates.single { (x, y) ->
        (x + y) - xMinPlusYMin == d2026ToBL
    }
    return answer.toList().joinToString(",")
}