package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.readResourceLines
import lv.n3o.aoc2026.util.toHuman
import java.math.BigDecimal

fun day11() = Day(readResourceLines("day11.txt"), ::t1, ::t2)

private val INFINITY_BORDER = BigDecimal("10e500")
private val INFINITY = BigDecimal("10e1000")

private class Conditional(section: Section, val matches: Boolean) : Section(section.min, section.max, section.times) {
    override fun plus(value: BigDecimal): Section {
        return if (matches) super.plus(value) else Section(min, max, times)
    }

    override fun minus(value: BigDecimal): Section {
        return if (matches) super.minus(value) else Section(min, max, times)
    }

    override fun fromMinus(value: BigDecimal): Section {
        return if (matches) super.fromMinus(value) else Section(min, max, times)
    }
}

private open class Section(val min: BigDecimal, val max: BigDecimal, val times: Long = 1) : Comparable<Section> {

    fun split(op: String, value: BigDecimal): List<Conditional> {
        return when (op) {
            ">" -> when {
                value < min -> listOf(Conditional(this, true))
                value >= max -> listOf(Conditional(this, false))
                else -> listOf(
                    Conditional(Section(min, value, times), false),
                    Conditional(Section(value + 1.toBigDecimal(), max, times), true)
                )
            }

            "<" -> when {
                value > max -> listOf(Conditional(this, true))
                value <= min -> listOf(Conditional(this, false))
                else -> listOf(
                    Conditional(Section(min, value - 1.toBigDecimal(), times), true),
                    Conditional(Section(value, max, times), false)
                )
            }

            else -> throw IllegalArgumentException("Unknown operator $op")
        }
    }

    open fun plus(value: BigDecimal): Section {
        return Section(min + value, max + value, times)
    }

    open fun minus(value: BigDecimal): Section {
        return Section(min - value, max - value, times)
    }

    open fun fromMinus(value: BigDecimal): Section {
        return Section(value - max, value - min, times)
    }

    fun includes(x: BigDecimal) = x in min..max

    override fun compareTo(other: Section): Int {
        val start = min.compareTo(other.min)
        val end = max.compareTo(other.max)
        return if (start == 0) end else start
    }

    fun tryMerge(other: Section): Section? {
        val minMatch = min == other.min || (min < -INFINITY_BORDER && other.min < -INFINITY_BORDER)
        val maxMatch = max == other.max || (max > INFINITY_BORDER && other.max > INFINITY_BORDER)

        if (minMatch && maxMatch) return Section(
            min.coerceAtMost(other.min),
            max.coerceAtLeast(other.max),
            times + other.times
        )

        return null
    }

    override fun toString() = "[${min.toHuman()}..${max.toHuman()}]($times)"
}

private fun t1(input: List<String>): Long {
    var acc = 2026L
    for (line in input) {
        val parts = line.split(" ").drop(2)

        if (parts.size == 7) {
            val cond = parts[6].toLong()
            val delta = acc - cond
            if (parts[5] == ">" && delta < 0) continue
            if (parts[5] == "<" && delta > 0) continue
        }
        val op1 = parts[0].toLongOrNull() ?: acc
        val op2 = parts[2].toLongOrNull() ?: acc
        acc = when (parts[1]) {
            "+" -> op1 + op2
            "-" -> op1 - op2
            else -> throw IllegalArgumentException("Unknown operator ${parts[1]}")
        }
    }
    return acc
}

private fun t2(input: List<String>): Long {
    var acc = listOf(Section(-INFINITY, INFINITY))
    for (line in input) {
        val parts = line.split(" ").drop(2)

        if (parts.size == 7) {
            acc = acc.flatMap { it.split(parts[5], parts[6].toBigDecimal()) }
        }

        acc = if (parts[1] == "-") {
            if (parts[0] == "acc") {
                acc.map { it.minus(parts[2].toBigDecimal()) }
            } else {
                acc.map { it.fromMinus(parts[0].toBigDecimal()) }
            }
        } else {
            acc.map { it.plus(parts[0].toBigDecimalOrNull() ?: parts[2].toBigDecimal()) }
        }
        acc = acc.sorted()

        if (parts.size == 7) {
            acc = acc.fold(emptyList()) { l, next ->
                if (l.isEmpty()) {
                    listOf(next)
                } else {
                    val merge = l.last().tryMerge(next)
                    merge?.let { l.dropLast(1) + it } ?: (l + next)
                }
            }
        }
    }
    return acc.map { if (it.includes(2026.toBigDecimal())) it.times else 0L }.sum()
}
