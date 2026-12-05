package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.readResourceLines

fun day04() = Day(readResourceLines("day04.txt"), ::t1, ::t2)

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
