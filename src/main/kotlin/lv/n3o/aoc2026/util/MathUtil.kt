package lv.n3o.aoc2026.util

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.sqrt

fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

fun isqrt(a: Long): Long {
    var r = sqrt(a.toDouble()).toLong()
    while (r * r > a) r--
    while ((r + 1) * (r + 1) <= a) r++
    return r
}

fun BigDecimal.toHuman(significantDigits: Int = 6, infinity: BigDecimal = BigDecimal("10e500")): String {
    if (compareTo(BigDecimal.ZERO) == 0) return "0"
    if (this > infinity) return "+inf"
    if (this < -infinity) return "-inf"

    val limits = BigDecimal("10e${significantDigits + 1}")
    if (abs() < limits) return this.toPlainString()

    val stripped = this.stripTrailingZeros()
    val exponent = stripped.precision() - stripped.scale() - 1
    val normalized = stripped.movePointLeft(exponent)
        .round(MathContext(significantDigits))
        .stripTrailingZeros()

    return "${normalized.toPlainString()}e$exponent"
}