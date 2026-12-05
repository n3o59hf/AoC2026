package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.readResourceText

fun day02() = Day(readResourceText("day02.txt").toList(), ::t1, ::t2)

private fun t1(input: List<Char>): Int {
    val distanceTravelled = sequence<Pair<Pair<Char, Char>, Int>> {
        val stations = listOf('r', 'o', 'y', 'g', 'b', 'v')

        for (station in stations) {
            for (nextStation in stations) {
                yield(
                    Pair(station, nextStation) to ((stations.size - stations.indexOf(station) + stations.indexOf(
                        nextStation
                    ) -1 )% stations.size + 1
                           )
                )
            }
        }
    }.toMap()

    return input.fold(Pair('r', 0), { acc, x ->
        Pair(x, acc.second + distanceTravelled[Pair(acc.first, x)]!!)
    }).second
}

private fun t2(input: List<Char>): Int = input.count() *6 -5
