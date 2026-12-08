package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.C2
import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.gcd
import lv.n3o.aoc2026.util.readResourceLines
import kotlin.math.absoluteValue

fun day07() = Day(readResourceLines("day07.txt"), ::t1, ::t2)


@Suppress("SameParameterValue")
private fun solve(input: List<String>, findable: String): String {
    val map = mutableMapOf<String, C2>()

    val deque = ArrayDeque(input)

    while (deque.isNotEmpty()) {
        val exp = deque.removeFirst()
        val parts = exp.split(" ")
        val target = parts[0]

        when {
            parts[2] == "at" -> {
                map[target] = C2.parse(parts[3])
            }

            parts[2] == "between" -> {
                val aC = map[parts[3]]
                val bC = map[parts[5]]
                if (aC != null && bC != null) {
                    map[target] = aC.inBetween(bC)
                }
            }

            else -> {
                val aC = map[parts[4]]
                if (aC != null) {
                    map[target] = C2.parse(parts[2]) + aC
                }
            }
        }


        if (!map.containsKey(target)) {
            deque.addLast(exp)
        } else {
            if (target == findable) break
        }
    }

    return map[findable]!!.let { (x, y) -> "$x,$y" }
}

private fun t1(input: List<String>) = solve(input, "SHOVEL")

private class Equation(private val mutableCoefficients: MutableMap<String, Int>, var constant: C2) {
    val coefficients: Map<String, Int>
        get() = mutableCoefficients

    operator fun get(coefficient: String) = coefficients[coefficient] ?: 0
    operator fun set(coefficient: String, value: Int) {
        if (value == 0) mutableCoefficients.remove(coefficient) else mutableCoefficients[coefficient] = value
    }

    fun updateCoefficients(f: (Int) -> Int) {
        mutableCoefficients.replaceAll { _, i -> f(i) }
    }

    fun simplify() {
        val c = constant
        val divider = (coefficients.values + listOf(constant.x, constant.y)).fold(0) { acc, value ->
            gcd(acc, value.absoluteValue)
        }
        if (divider > 1) {
            updateCoefficients { value -> value / divider }
            constant = c / divider
        }

    }

    companion object {
        fun construct(
            vararg coefficients: Pair<String, Int>, constant: C2 = C2.ZERO
        ) = Equation(coefficients.toMap().toMutableMap(), constant)
    }
}

@Suppress("SameParameterValue")
private fun solve2(input: List<String>, findable: String): String {
    val rows = mutableListOf<Equation>()

    for (line in input) {
        val parts = line.split(" ")
        val target = parts[0]
        rows.add(
            when {
                parts[2] == "at" -> Equation.construct(
                    target to 1, constant = C2.parse(parts[3]).inverse()
                )

                parts[2] == "between" -> Equation.construct(
                    target to 2, parts[3] to -1, parts[5] to -1
                )

                else -> Equation.construct(
                    target to 1, parts[4] to -1, constant = C2.parse(parts[2]).inverse()
                )
            }
        )
    }

    val variables = rows.flatMap { it.coefficients.keys }.toSet().sortedBy { if (it == findable) 1 else -1 }
    val used = BooleanArray(rows.size)

    for (v in variables) {
        val (from, equation) = rows.withIndex().firstOrNull { (i, eq) -> !used[i] && eq.coefficients.containsKey(v) }
            ?: continue
        used[from] = true
        val pivot = equation[v]

        for ((to, other) in rows.withIndex()) {
            if (to == from) continue
            val coefficient = other[v]

            other.updateCoefficients { value -> value * pivot }
            for ((column, value) in equation.coefficients) {
                other[column] = other[column] - coefficient * value
            }
            other.constant = other.constant * pivot - equation.constant * coefficient

            other.simplify()
        }
    }


    val answer = rows.first { it[findable] != 0 && it.coefficients.size == 1 }
    return (answer.constant.inverse() / answer[findable]).toString()
}

private fun t2(input: List<String>) = solve2(input, "X")