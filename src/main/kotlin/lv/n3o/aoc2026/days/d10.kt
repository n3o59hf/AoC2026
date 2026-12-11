package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.C2
import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.parseGrid
import lv.n3o.aoc2026.util.readResourceLines
import java.util.*

fun day10(): Day<*, *> = Day(parse(readResourceLines("day10.txt")), ::t1, ::t2)

private enum class Cell {
    WALL,
    ROBOT,
    SHELTER,
    GROUND
}

private fun parse(lines: List<String>): List<Map<C2, Cell>> {
    val fields = mutableListOf<StringBuilder>()
    fields.add(StringBuilder())

    lines.forEach { l ->
        if (l.isBlank()) {
            fields.add(StringBuilder())
        } else {
            fields.last().append(l).append('\n')
        }
    }

    return fields.map {
        parseGrid(it.toString(), { c ->
            when (c) {
                '#' -> Cell.WALL
                '.' -> Cell.GROUND
                '@' -> Cell.ROBOT
                'S' -> Cell.SHELTER
                else -> throw IllegalArgumentException("Unknown tile $c")
            }
        })
    }
}

private fun distanceField(input: Map<C2, Cell>): Map<C2, Int> {
    val field = mutableMapOf<C2, Int>()
    var current = input.entries.filter { it.value == Cell.SHELTER }.map { it.key }.toSet()
    var steps = 0
    while (current.isNotEmpty()) {
        val next = mutableSetOf<C2>()
        for (c in current) {
            if (field.contains(c)) continue
            field[c] = steps
            next.addAll(c.neighbors4().filter { input[it] != Cell.WALL })
        }
        current = next
        steps++
    }

    return field
}

private fun t1(input: List<Map<C2, Cell>>): Long {
    return input.map { field ->
        val distanceField = distanceField(field)
        field.entries.filter { it.value == Cell.ROBOT }.map { it.key }
            .sumOf { distanceField[it]?.toLong() ?: error("Path not found") }
    }.reduce { a, b -> a * b }
}

private fun t2(input: List<Map<C2, Cell>>): Long {
    val moves = C2.ZERO.neighbors4()
    return input.map { field ->
        val distanceField = distanceField(field)
        fun Set<C2>.distanceScore() = maxOf { distanceField[it]!!.toLong() }

        val start = field.entries.filter { it.value == Cell.ROBOT }.map { it.key }.toSet()
        val finish = field.entries.filter { it.value == Cell.SHELTER }.map { it.key }.toSet()

        val leastPositions = mutableMapOf<Set<C2>, Int>()

        data class PriorityCoord(val set: Set<C2>, val steps: Int) : Comparable<PriorityCoord> {
            val score = set.distanceScore() + steps
            override fun compareTo(other: PriorityCoord): Int = score.compareTo(other.score)
        }

        val priorityQueue = PriorityQueue<PriorityCoord>()
        priorityQueue.add(PriorityCoord(start, 0))

        while (!leastPositions.containsKey(finish)) {
            val next = priorityQueue.remove()
            if (leastPositions.contains(next.set) && leastPositions[next.set]!! <= next.steps) continue
            leastPositions[next.set] = next.steps

            for (m in moves) {
                val newSet = mutableSetOf<C2>()
                for (c in next.set) {
                    newSet += if (field[c + m] == Cell.WALL) c else c + m
                }
                if (leastPositions.contains(newSet) && leastPositions[newSet]!! <= next.steps + 1) continue
                priorityQueue.add(PriorityCoord(newSet, next.steps + 1))
            }
        }

        leastPositions[finish]!!.toLong()
    }.reduce { a, b -> a * b }
}

