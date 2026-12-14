package aoc2026.day_01

import utils.AocTask
import utils.extensions.numsInt

object Day1: AocTask() {

    override fun executeTask() {

        val ids = input.numsInt()
        val grouped = ids.groupingBy { it }.eachCount()
        solvePart1 {
            // Part 1
            val result = grouped.entries.sortedByDescending { it.value }.take(3).fold(1) { acc, e -> acc * e.key }
            println("Part 1 result: $result")
        }

        solvePart2 {
            // Part 2
            val result = grouped.entries.sortedBy { it.value }.take(3).fold(1) { acc, e -> acc * e.key }
            println("Part 2 result: $result")
        }
    }
}