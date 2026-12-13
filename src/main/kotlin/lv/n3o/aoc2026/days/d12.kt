package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.C2
import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.parseGrid
import lv.n3o.aoc2026.util.readResourceLines
import java.io.Serializable

private data class Room(val name: Char, val recursive: Map<C2, Char>, val mundane: Map<C2, Char>) {
    val topLeft = mundane.keys.min()
    val bottomRight = mundane.keys.max()
    val left = C2(topLeft.x, (topLeft.y + bottomRight.y) / 2)
    val right = C2(bottomRight.x, (topLeft.y + bottomRight.y) / 2)
    val top = C2((topLeft.x + bottomRight.x) / 2, topLeft.y)
    val bottom = C2((topLeft.x + bottomRight.x) / 2, bottomRight.y)

    fun fillMundanePaths(from: Hole): Map<Hole, Long> {
        var current = listOf(
            when (from) {
                Hole.LEFT -> left
                Hole.UP -> top
                Hole.RIGHT -> right
                Hole.DOWN -> bottom
            }
        )
        val steps = mutableMapOf<C2, Long>()
        var step = 0L

        while (current.isNotEmpty()) {
            current.forEach {
                if (!steps.containsKey(it)) steps[it] = step
            }
            current =
                current.flatMap { it.neighbors4() }.filter { mundane[it] == '.' }.filter { !steps.containsKey(it) }
            step++
        }

        return mapOf(
            Hole.LEFT to (steps[left] ?: -1),
            Hole.UP to (steps[top] ?: -1),
            Hole.RIGHT to (steps[right] ?: -1),
            Hole.DOWN to (steps[bottom] ?: -1)
        )
    }

    fun fillRecursivePaths(from: Hole, lookup: (Char, Hole, Hole) -> Long): Map<Hole, Long> {
        var current = listOf(
            from to when (from) {
                Hole.LEFT -> left
                Hole.UP -> top
                Hole.RIGHT -> right
                Hole.DOWN -> bottom
            }
        )
        val steps = mutableMapOf<Pair<Hole, C2>, Long>()
        steps[current.first()] = 0

        while (current.isNotEmpty()) {
            val nextToVisit = mutableSetOf<Pair<Hole, C2>>()

            current.forEach { (direction, cell) ->
                val subroom = recursive[cell]!!
                val step = steps[direction to cell]!!
                val valuesToCheck = Hole.entries.toSet() - direction
                valuesToCheck.forEach { to ->
                    val stepAdd = lookup(subroom, direction, to)
                    if (stepAdd == -1L) {
                        if (steps[to to cell] == null) {
                            steps[to to cell] = -1L
                        }
                    } else {
                        val newStep = step + stepAdd
                        if (newStep < (steps[to to cell] ?: Long.MAX_VALUE)) {
                            steps[to to cell] = newStep
                            val newCell = cell + to.c
                            val newFrom = to.opposite
                            if (recursive.containsKey(newCell) && newStep + 1 < (steps[newFrom to newCell]
                                    ?: Long.MAX_VALUE)
                            ) {
                                steps[newFrom to newCell] = newStep + 1
                                nextToVisit.add(newFrom to newCell)
                            }
                        }
                    }
                }
            }

            current = nextToVisit.toList()
        }

        return mapOf(
            Hole.LEFT to (steps[Hole.LEFT to left] ?: -1),
            Hole.UP to (steps[Hole.UP to top] ?: -1),
            Hole.RIGHT to (steps[Hole.RIGHT to right] ?: -1),
            Hole.DOWN to (steps[Hole.DOWN to bottom] ?: -1)
        )
    }


}

private fun parse(input: List<String>): List<Room> {
    val fields = mutableListOf<StringBuilder>()
    fields.add(StringBuilder())

    input.forEach { l ->
        if (l.isBlank()) {
            fields.add(StringBuilder())
        } else {
            fields.last().append(l).append('\n')
        }
    }

    return fields.map { it.toString() }.windowed(3, 4).map { (room, recursive, mundane) ->
        Room(
            room.dropWhile { it != '"' }[1],
            parseGrid(recursive) { it },
            parseGrid(mundane) { it })
    }
}

fun day12(): Day<*, *> = Day(parse(readResourceLines("day12.txt")), ::t1, { "*" })

private enum class Hole(val mask: Int, val c: C2) : Serializable {
    LEFT(0b0001, C2.LEFT), UP(0b0010, C2.UP), RIGHT(0b0100, C2.RIGHT), DOWN(0b1000, C2.DOWN);

    val opposite
        get() = when (this) {
            LEFT -> RIGHT
            UP -> DOWN
            RIGHT -> LEFT
            DOWN -> UP
        }
}

@JvmInline
private value class PathDescription private constructor(val descriptor: Int) {


    constructor(from: Hole, to: Hole, depth: Int) : this((from.mask or to.mask) or (depth shl 4))

    val up get() = descriptor and Hole.UP.mask != 0
    val right get() = descriptor and Hole.RIGHT.mask != 0
    val left get() = descriptor and Hole.LEFT.mask != 0
    val down get() = descriptor and Hole.DOWN.mask != 0

    val depth get() = descriptor shr 4

    override fun toString(): String {
        return "PD(urld:${listOf(up, right, left, down).map { if (it) "1" else "0" }.joinToString("")} depth=$depth)"
    }
}

private class Labyrinth(rooms: List<Room>) {
    private val RECURSION_DEPTH = 9

    inner class RoomPath(val room: Room) {
        val paths = mutableMapOf<PathDescription, Long>()

        fun calculatePath(from: Hole, to: Hole, depth: Int): Long {
            paths[PathDescription(from, to, depth)]?.let {
                return it
            }
            if (depth >= RECURSION_DEPTH) {
                for ((exit, value) in room.fillMundanePaths(from)) {
                    val desc = PathDescription(from, exit, depth)

                    paths[desc] = value
                }
                return calculatePath(from, to, depth)
            } else {
                for ((exit, value) in room.fillRecursivePaths(from) { room, from, to ->
                    path(
                        room,
                        from,
                        to,
                        depth + 1
                    )
                }) {
                    val desc = PathDescription(from, exit, depth)
                    paths[desc] = value
                }
                return calculatePath(from, to, depth)
            }
        }

    }

    val paths = rooms.associate { it.name to RoomPath(it) }

    fun path(room: Char, from: Hole, to: Hole, depth: Int = 0): Long {
        return paths[room]!!.calculatePath(from, to, depth)
    }


}

private fun t1(input: List<Room>): Long {
    return Labyrinth(input).path('T', Hole.LEFT, Hole.RIGHT)
}