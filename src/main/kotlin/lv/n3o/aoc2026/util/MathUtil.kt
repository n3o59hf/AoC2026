package lv.n3o.aoc2026.util

fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)