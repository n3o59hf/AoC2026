package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.*

fun day09(): Day<*, *> = Day(readGrid("day09.txt", Tile::mapper), ::t1, ::t2)

private sealed class Tile(
    val value: Int,
    val symbol: Char,
    val left: Boolean = false,
    val right: Boolean = false,
    val up: Boolean = false,
    val down: Boolean = false
) {
    object Obstruction : Tile(0, '#')
    object Damaged : Tile(0, '.')
    object Vertical : Tile(2, '|', up = true, down = true)
    object Horizontal : Tile(3, '-', left = true, right = true)
    object BelowRight : Tile(5, 'F', right = true, down = true)
    object BelowLeft : Tile(7, '7', left = true, down = true)
    object AboveRight : Tile(11, 'L', right = true, up = true)
    object AboveLeft : Tile(13, 'J', left = true, up = true)

    companion object {
        fun mapper(c: Char) = values.first { it.symbol == c }

        val values = listOf(Obstruction, Damaged, Vertical, Horizontal, BelowRight, BelowLeft, AboveRight, AboveLeft)
    }

    fun allowed(left: Tile, right: Tile, up: Tile, down: Tile) =
        this != Obstruction && this != Damaged && (left == Damaged || this.left == left.right) && (right == Damaged || this.right == right.left) && (up == Damaged || this.up == up.down) && (down == Damaged || this.down == down.up)

    override fun toString() = symbol.toString()

}

private fun Map<C2, Tile>.getCell(x: Int, y: Int) = this.getCell(x, y, Tile.Obstruction)


private fun quickRepair(input: Map<C2, Tile>): Map<C2, Tile> {
    val map = input.toMutableMap()
    val maxX = map.keys.maxOf { it.x }
    val maxY = map.keys.maxOf { it.y }

    fun setCell(x: Int, y: Int, value: Tile) {
        map[C2(x, y)] = value
    }

    var modified = true
    while (modified) {
        modified = false
        for (x in 0..maxX) {
            for (y in 0..maxY) {
                val cell = map.getCell(x, y)
                if (cell == Tile.Damaged) {
                    val candidates = mutableListOf<Tile>()
                    for (c in Tile.values) if (c.allowed(
                            map.getCell(x - 1, y), map.getCell(x + 1, y), map.getCell(x, y - 1), map.getCell(x, y + 1)
                        )
                    ) candidates.add(c)
                    if (candidates.size == 1) {
                        modified = true
                        setCell(x, y, candidates.first())
                    }
                }
            }
        }
    }

    return map
}


private fun t1(input: Map<C2, Tile>): Long {
    val map = quickRepair(input)

    return map.entries.sumOf { (c, t) -> (1 + c.y + 1000 * c.x).toLong() * t.value.toLong() }
}

private fun Map<C2, Tile>.findDamagedSeqgment(x: Int, y: Int): Set<C2> {
    val toCheck = ArrayDeque<C2>()
    val damaged = mutableSetOf<C2>()
    toCheck.addLast(C2(x, y))

    while (toCheck.isNotEmpty()) {
        val current = toCheck.removeFirst()
        if (getCell(current.x, current.y) == Tile.Damaged) {
            damaged.add(current)
            listOf(
                C2(current.x - 1, current.y),
                C2(current.x + 1, current.y),
                C2(current.x, current.y - 1),
                C2(current.x, current.y + 1)
            ).forEach { if (!damaged.contains(it)) toCheck.addLast(it) }
        }
    }

    return damaged
}

private fun fillSeqment(input: Map<C2, Tile>, segment: List<C2>): List<Map<C2, Tile>> {
    if (segment.isEmpty()) return listOf(mapOf())

    val current = segment.first()
    val rest = segment.drop(1)

    val x = current.x
    val y = current.y

    val candidates = mutableListOf<Tile>()
    for (c in Tile.values) if (c.allowed(
            input.getCell(x - 1, y), input.getCell(x + 1, y), input.getCell(x, y - 1), input.getCell(x, y + 1)
        )
    ) candidates.add(c)

    return candidates.flatMap { candidate ->

        fillSeqment(input.plus(current to candidate), rest).map { it.plus(current to candidate) }
    }


}

private fun Map<C2, Tile>.connections(c: C2): List<C2> {
    val ret = mutableListOf<C2>()
    val tile = getCell(c.x, c.y)
    if (tile.right) ret.add(C2(c.x + 1, c.y))
    if (tile.left) ret.add(C2(c.x - 1, c.y))
    if (tile.up) ret.add(C2(c.x, c.y - 1))
    if (tile.down) ret.add(C2(c.x, c.y + 1))

    return ret
}

private fun Map<C2, Tile>.hasNoValidCandidate(c: C2): Boolean = Tile.values.none { tile ->
    tile.allowed(
        getCell(c.x - 1, c.y), getCell(c.x + 1, c.y), getCell(c.x, c.y - 1), getCell(c.x, c.y + 1)
    )
}

private fun Map<C2, Tile>.strandsAdjacentDamaged(cell: C2, exclude: C2): Boolean {
    val neighbors = listOf(
        C2(cell.x - 1, cell.y), C2(cell.x + 1, cell.y), C2(cell.x, cell.y - 1), C2(cell.x, cell.y + 1)
    )
    return neighbors.any { n ->
        n != exclude && getCell(n.x, n.y) == Tile.Damaged && hasNoValidCandidate(n)
    }
}

private fun Map<C2, Tile>.getNextPath(prev: C2, curr: C2): C2? = connections(curr).singleOrNull { it != prev }

private fun Map<C2, Tile>.checkLoopLength(start: C2): Int? {
    if (get(start) == Tile.Damaged) return null
    var current = connections(start).firstOrNull() ?: return null
    var previous = start

    var counter = 0
    while (current != start) {
        counter++
        val next = getNextPath(previous, current) ?: return null
        if (get(next) == Tile.Damaged) return null
        previous = current
        current = next
    }
    return counter
}

private fun patchLoops(input: Map<C2, Tile>): Map<C2, Tile> {
    // segment
    val damagedSegments = mutableSetOf<Set<C2>>()
    val damaged = mutableSetOf<C2>()
    for (c in input.keys) {
        if (input.getCell(c.x, c.y) == Tile.Damaged) {
            if (!damaged.contains(c)) {
                val segment = input.findDamagedSeqgment(c.x, c.y)
                damagedSegments.add(segment)
                damaged.addAll(segment)
            }
        }
    }

    val map = input.toMutableMap()

    val patches = damagedSegments.map { segment ->
        fillSeqment(map, segment.toList())
    }

    for (p in patches) {
        map.putAll(p.commonEntries())
    }

    val remainingSegments =
        patches.map { it.map { segment -> segment.filter { (k, v) -> map[k] != v } } }.map { segments ->
            segments.filter {
                val patchedMap = map + it
                it.keys.all { k -> patchedMap.checkLoopLength(k) == null }
            }
        }

    for (segment in remainingSegments) {
        map.putAll(segment.commonEntries())
    }

    return map
}

private fun heavyRepair(input: Map<C2, Tile>): Map<C2, Tile> {
    val map = patchLoops(patchLoops(input)).toMutableMap()

    val visitable = map.values.count { it != Tile.Obstruction }

    val start = map.entries.first { it.value != Tile.Damaged && it.value != Tile.Obstruction }.key
    val path = mutableListOf(map.connections(start).first(), start)
    val modifiable = map.entries.filter { it.value == Tile.Damaged }.map { it.key }.toSet()

    while (path.size < visitable) {
        val (previous, current) = path.takeLast(2)
        val x = current.x
        val y = current.y
        val damaged = current in modifiable
        if (damaged) {
            // do iteration
            val candidates = mutableListOf<Tile>()
            for (c in Tile.values) if (c.allowed(
                    map.getCell(x - 1, y), map.getCell(x + 1, y), map.getCell(x, y - 1), map.getCell(x, y + 1)
                )
            ) candidates.add(c)

            while (true) {
                val index = candidates.indexOf(map[current]) + 1

                if (index == candidates.size) {
                    map[current] = Tile.Damaged
                    do {
                        path.removeLast()
                    } while (!modifiable.contains(path.last()))
                    break
                } else {
                    val candidate = candidates[index]
                    map[current] = candidate
                    val next = map.getNextPath(previous, current) ?: error("Wrong tile @ $current ")
                    if (next != start && !map.strandsAdjacentDamaged(current, exclude = next)) {
                        path.add(next)
                        break
                    }
                }
            }

        } else {
            val next = map.getNextPath(previous, current) ?: error("Wrong tile @ $current ")
            if (next != start) {
                path.add(next)
            } else {
                do {
                    path.removeLast()
                } while (!modifiable.contains(path.last()))
            }
        }
    }

    return map
}

private fun t2(input: Map<C2, Tile>): Long {
    val map = quickRepair(input)

    val repairedMap = heavyRepair(map)

    return repairedMap.entries.sumOf { (c, t) -> (1 + c.y + 1000 * c.x).toLong() * t.value.toLong() }
}