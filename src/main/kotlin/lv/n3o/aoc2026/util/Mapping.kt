package lv.n3o.aoc2026.util

fun <K, V> List<Map<K, V>>.commonEntries(): Map<K, V> {
    if (isEmpty()) return emptyMap()

    return map { it.entries }.reduce { acc, entries -> acc.intersect(entries) }.associate { it.key to it.value }
}

fun <T : Any> Map<C2, T>.getCell(x: Int, y: Int, default: T) = this[C2(x, y)] ?: default

@Suppress("unused")
fun <T : Any> Map<C2, T>.print(default: Char = ' ', f: (T) -> Char) {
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
        for (x in minX..maxX) row.append(get(C2(x, y))?.let { f(it) } ?: default)
        println(row)
    }
}