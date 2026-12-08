package lv.n3o.aoc2026.util

import kotlin.math.sqrt

fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

fun isqrt(a: Long): Long {
    var r = sqrt(a.toDouble()).toLong()
    while (r * r > a) r--
    while ((r + 1) * (r + 1) <= a) r++
    return r
}