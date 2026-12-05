package lv.n3o.aoc2026.util

class Day<I, R>(
    val input: I,
    val t1: (I) -> R,
    val t2: (I) -> R
) {
    val t1Result: R
        get() = t1(input)

    val t2Result: R
        get() = t2(input)
}

private object Resources

fun readResourceText(name: String): String =
    Resources.javaClass.classLoader.getResourceAsStream(name)!!.reader().use { it.readText() }

fun readResourceLines(name: String): List<String> =
    readResourceText(name).lines().let { if (it.lastOrNull() == "") it.dropLast(1) else it }
