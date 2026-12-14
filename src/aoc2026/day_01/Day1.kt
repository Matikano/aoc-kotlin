package aoc2026.day_01

import utils.AocTask
import utils.extensions.numsInt
import kotlin.math.absoluteValue
import kotlin.math.sign
import kotlin.time.measureTime

object Day1: AocTask() {

    override fun executeTask() {

        val ids = input.numsInt()
        val grouped = ids.groupingBy { it }.eachCount()
        solvePart1 {
            // Part 1
            grouped.entries.sortedByDescending { it.value }.take(3).fold(1) { acc, e -> acc * e.key }
        }

        solvePart2 {
            // Part 2
           grouped.entries.sortedBy { it.value }.take(3).fold(1) { acc, e -> acc * e.key }
        }
    }
}