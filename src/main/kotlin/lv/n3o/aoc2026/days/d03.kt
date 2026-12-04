package lv.n3o.aoc2026.days

data class Day03(
    val input: List<String> = object {}.javaClass.classLoader.getResourceAsStream("day03.txt").reader().readAllLines(),
    val t1: (List<String>) -> Int = ::t1,
    val t2: (List<String>) -> Int = ::t2
) {
    val t1Result
        get() = t1(input)

    val t2Result
        get() = t2(input)

}

private fun List<String>.t(x: Int, y: Int) = when {
    x < 0 -> false
    y < 0 -> false
    this.size <= y -> false
    this[y].length <= x -> false
    else -> this[y][x] == '#'
}


private fun t1(input: List<String>): Int {
    var squares = 0
    for ((y, line) in input.withIndex()) {
        if (y == 0) continue
        for ((x, char) in line.withIndex()) {
            if (x == 0) {
                continue
            }
            if (char == '#') {
                val maxSquare = minOf(x, y)

                for (i in 1..maxSquare) {
                    if (input.t(x - i, y) && input.t(x, y - i) && input.t(x - i, y - i)) squares++
                }
            }
        }
    }

    return squares
}

private fun t2(input: List<String>): Int {
    var squares = 0
    for ((y, line) in input.withIndex()) {
        if (y == 0) continue
        for ((x, char) in line.withIndex()) {
            if (x == 0) {
                continue
            }

            if (char == '#') {

                val maxSquare = minOf(x, y)
                    for (i in 1..maxSquare) {
                        if (input.t(x - i, y) && input.t(x, y - i) && input.t(x - i, y - i)) squares++
                    }
                for (i in 1..maxOf(x,y)) {
                    for (j in 1..maxOf(x, y)) {
                        if (input.t(x - i, y - j) && input.t(x+(j-i), y - (i+j)) && input.t(x + j, y - i)) squares++
                    }
                }
            }
        }
    }

    return squares
}
