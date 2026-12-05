package lv.n3o.aoc2026.days

import kotlin.collections.joinToString

data class Day04(
    val input: List<String> = object {}.javaClass.classLoader.getResourceAsStream("day04.txt").reader().readAllLines(),
    val t1: (List<String>) -> Int = ::t1,
    val t2: (List<String>) -> Int = ::t2
) {
    val t1Result
        get() = t1(input)

    val t2Result
        get() = t2(input)

}

private fun getPatternLength(barcode: String): Int {
    var i = 0
    nextSplit@while(true) {
        i++
        val splits = barcode.windowed(i,i,true)
        val last = splits.last().padEnd(i, '?')

        val variants = splits.dropLast(1) + last

        for(x in 0..<i) {
            var position = '?'
            variants.forEach { v ->
                val vx = v[x]
                if (position == '?') position = vx
                else if (position != vx && vx != '?') {
                    continue@nextSplit
                }
            }
        }

        return i
    }
}

private fun t1(input: List<String>)=
    input.sumOf { b-> getPatternLength(b)}


private fun t2(input: List<String>) =
    getPatternLength((input.joinToString("")))
