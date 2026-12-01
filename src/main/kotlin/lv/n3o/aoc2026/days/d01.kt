package lv.n3o.aoc2026.days

data class Day01(
    val input: List<Int> = object{}.javaClass.classLoader.getResourceAsStream("day01.txt").reader().readAllLines().map { it.toInt() },
    val t1 : (List<Int>) -> Int = ::t1,
    val t2: (List<Int>) -> Int = ::t2
) {
    val t1Result
        get() = t1(input)

    val t2Result
        get() = t2(input)

}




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
