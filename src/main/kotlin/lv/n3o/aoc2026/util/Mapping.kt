package lv.n3o.aoc2026.util

import lv.n3o.aoc2026.days.Tile
import lv.n3o.aoc2026.days.getCell

fun <K, V> List<Map<K, V>>.commonEntries(): Map<K, V> {
    if (isEmpty()) return emptyMap()

    return map { it.entries }.reduce { acc, entries -> acc.intersect(entries) }.associate { it.key to it.value }
}


@Suppress("unused")
fun Map<C2, Tile>.print() {
    if (keys.isEmpty()) {
        println("X")
        return
    }
    val minX = keys.minOf { it.x }
    val minY = keys.minOf { it.y }


    val maxX = keys.maxOf { it.x }
    val maxY = keys.maxOf { it.y }

    for (y in minY..maxY) {
        val row = StringBuilder()
        for (x in minX..maxX) row.append(getCell(x, y).symbol)
        println(row)
    }
}