package lv.n3o.aoc2026.days

import lv.n3o.aoc2026.util.Day
import lv.n3o.aoc2026.util.readResourceText


fun day05(): Day<*, *> = Day(parseInput(readResourceText("day05.txt")), ::t1, ::t2)

private sealed class Operation {
    data class Append(val value: Long) : Operation()
    data class Multiply(val value: Long) : Operation()
    data class Divide(val value: Long) : Operation()
    data class Replace(val from: String, val to: String) : Operation()
    data object Oct : Operation()
    data object Bksp : Operation()

    operator fun invoke(input: String): String = when (this) {
        is Append -> input.toLong() * 10 + value
        is Multiply -> input.toLong() * value
        is Divide -> input.toLong() / value
        is Replace -> input.replace(from, to)
        Oct -> input.toLong().toString(8)
        Bksp -> input.dropLast(1).takeIf { it.isNotEmpty() } ?: "0"
    }.toString()

    companion object {
        fun parse(input: String): Operation = when {
            input == "oct" -> Oct
            input == "bksp" -> Bksp
            input.first() == '/' -> Divide(input.drop(1).toLong())
            input.first() == '*' -> Multiply(input.drop(1).toLong())
            input.contains("->") -> input.split("->").let { (a, b) -> Replace(a, b) }
            else -> Append(input.toLong())
        }
    }
}

private fun parseInput(input: String) =
    input.split(" ").map { it.dropLast(1).drop(1) }.map(Operation::parse)


private fun t1(input: List<Operation>): Long {
    fun recurse(display: String, levels: Int = 3): List<String> {
        if (levels == 0) return listOf(display)
        return input.map { it(display) }.flatMap { recurse(it, levels - 1) }
    }

    return recurse("0", 3).distinct().sumOf(String::toLong)
}


private fun t2(input: List<Operation>): Long {
    val fixedNumbers: MutableSet<String> = mutableSetOf()
    val currentNumbers = mutableSetOf("0")

    while (currentNumbers.isNotEmpty()) {
        val newNumbers = currentNumbers.flatMap { number -> input.map { input -> input(number) } }
            .filter { it.length <= 4 }
            .toSet()

        currentNumbers.clear()
        newNumbers.forEach {
            if (fixedNumbers.add(it)) {
                currentNumbers.add(it)
            }
        }
    }


    return fixedNumbers.sumOf(String::toLong)
}

