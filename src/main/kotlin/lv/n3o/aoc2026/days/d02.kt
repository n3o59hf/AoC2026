package lv.n3o.aoc2026.days

data class Day02(
    val input: List<Char> = object {}.javaClass.classLoader.getResourceAsStream("day02.txt").reader().readAllAsString()
        .toCharArray().toList(),
    val t1: (List<Char>) -> Int = ::t1,
    val t2: (List<Char>) -> Int = ::t2
) {
    val t1Result
        get() = t1(input)

    val t2Result
        get() = t2(input)

}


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

    println(distanceTravelled)

    return input.fold(Pair('r', 0), { acc, x ->
        Pair(x, acc.second + distanceTravelled[Pair(acc.first, x)]!!)
    }).second
}

private fun t2(input: List<Char>): Int = input.count() *6 -5
