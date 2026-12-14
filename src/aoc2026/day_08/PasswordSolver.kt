package aoc2026.day_08

import kotlin.math.sqrt

data class PasswordSolver(
    private val seed: String,
    private val startIndex: Int,
    private val length: Int,
) {
    private val endIndex: Int get() = startIndex + length - 1

    private fun getNthChar(n: Long): Char {
        val length = seed.length.toLong()
        if (n < length)
            return seed[n.toInt()]
        var step = sqrt((n - length).toFloat()).toLong()
        while (!(length + (step - 1L) * step / 2L <= n && n < length + (step + 1L) * step / 2L))
            step += 1L
        val index = n - length - (step - 1L)*step / 2L
        val newIndex = step + step - 2L - index
        return getNthChar(newIndex)
    }

    fun solve(startOffset: Long = 0L): String =
        (0..< length).map { i ->
            getNthChar((startIndex + startOffset + i - 1))
        }.joinToString("")

}
