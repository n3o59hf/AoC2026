package lv.n3o.aoc2026.util

data class C2(val x: Int, val y: Int) {

    operator fun plus(other: C2) = C2(x + other.x, y + other.y)

    operator fun minus(other: C2) = C2(x - other.x, y - other.y)

    fun inverse() = C2(-x, -y)

    fun inBetween(other: C2) = C2((x + other.x) / 2, (y + other.y) / 2)

    operator fun times(factor: Int) = C2(x * factor, y * factor)

    operator fun div(divisor: Int) = C2(x / divisor, y / divisor)

    fun neighbors4() = listOf(C2(x - 1, y), C2(x + 1, y), C2(x, y - 1), C2(x, y + 1))

    override fun toString() = "$x,$y"

    companion object {
        val ZERO = C2(0, 0)
        fun parse(input: String): C2 {
            val (x, y) = input.split(",").map(String::toInt)
            return C2(x, y)
        }
    }
}