package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.isqrt
import lv.n3o.aoc2026.util.readResourceLines

fun day08(): Day<*, *> = Day(parse(readResourceLines("day08.txt")), ::t1, ::t2)

private fun parse(input: List<String>): Input {
    val input = input.map { it.split(": ").last() }
    val seed = input[0]
    val start = input[1].toInt()
    val length = input[2].toInt()
    return Input(seed, start, length)
}

private data class Input(
    val seed: String, val start: Int, val length: Int
)


private fun t1(input: Input): String {
    val from = input.start - 1
    val password = StringBuilder(input.seed)
    var fillIndex = 0
    while (password.length < from + input.length) {
        for (i in fillIndex * 2 downTo fillIndex) password.append(password[i])
        fillIndex++
    }
    return password.substring(from, from + input.length)
}


private class Password(val input: Input) {
    private val seed = input.seed
    private val length = seed.length.toLong()

    private fun calculateLength(steps: Long) = length + steps * (steps + 1) / 2
    private fun calculateStepCount(pos: Long) = (1 + isqrt(8 * (pos - length))) / 2
    fun getCharacter(i: Long): Char {
        var position = i
        while (position > length) {
            val step = calculateStepCount(position)
            position = calculateLength(step) + step - position
        }
        return seed[(position - 1).toInt()]
    }

    fun calculatePassword(offset: Long = 0L): String {
        return (0 until input.length).map { getCharacter(input.start + it.toLong() + offset) }.joinToString("")
    }
}

private fun t2(input: Input): String = Password(input).calculatePassword(100000000000000)
