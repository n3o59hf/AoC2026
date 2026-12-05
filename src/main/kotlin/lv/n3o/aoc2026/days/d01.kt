package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.readResourceLines

fun day01() = Day(readResourceLines("day01.txt").map { it.toInt() }, ::t1, ::t2)

private fun t1(input: List<Int> ): Int {
    val count: MutableMap<Int,Int> = hashMapOf()
    input.forEach { count[it] = count.getOrDefault(it, 0) + 1 }
    return count.entries.sortedBy { it.value }.map { it.key }.takeLast(3).fold(1, { acc, i -> acc * i })
}

private fun t2(input: List<Int> ): Int {
    val count: MutableMap<Int,Int> = hashMapOf()
    input.forEach { count[it] = count.getOrDefault(it, 0) + 1 }
    return count.entries.sortedBy { it.value }.map { it.key }.take(3).fold(1, { acc, i -> acc * i })
}
