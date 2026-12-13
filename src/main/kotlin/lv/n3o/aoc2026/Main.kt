package lv.n3o.aoc2026

import lv.n3o.aoc2026.days.*
import lv.n3o.aoc2026.util.Day
private val days: Map<Int, () -> Day<*, *>> = sortedMapOf(
    1 to ::day01,
    2 to ::day02,
    3 to ::day03,
    4 to ::day04,
    5 to ::day05,
    6 to ::day06,
    7 to ::day07,
    8 to ::day08,
    9 to ::day09,
    10 to ::day10,
    11 to ::day11,
    12 to ::day12
)

//@Suppress("RedundantNullableReturnType")
//private val specificDays: Set<Int>? = setOf(days.keys.max())
private val specificDays: Set<Int>? = null

private fun runDay(number: Int, factory: () -> Day<*, *>) {
    println("=== Day %02d ===".format(number))
    val day = factory()
    println("Task 1: ${day.t1Result}")
    println("Task 2: ${day.t2Result}")
}

fun main(args: Array<String>) {
    val selected: Set<Int>? = when {
        args.isEmpty() -> specificDays
        args.any { it.equals("all", ignoreCase = true) } -> null
        else -> args.map { it.toInt() }.toSet()
    }

    val toRun = days.filterKeys { selected == null || it in selected }
    toRun.forEach { (number, factory) -> runDay(number, factory) }
}
