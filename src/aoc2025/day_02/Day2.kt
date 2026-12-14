package aoc2025.day_02

import utils.AocTask
import utils.extensions.getDivisors
import kotlin.time.measureTime

object Day2: AocTask() {

    override fun executeTask() {
        // Parsing input
        val ranges = readToRanges()

        // Part 1
        measureTime {
            val invalidIds = ranges.flatMap { range -> range.toList().filter { it.isInvalidP1() } }
            println("Sum of invalid IDs = ${invalidIds.sum()}")
        }.let { println("Part 1 completed after = $it\n") }

        // Part 2
        measureTime {
            val invalidIds = ranges.flatMap { range -> range.toList().filter { it.isInvalidP2() } }
            println("Sum of invalid IDs = ${invalidIds.sum()}")
        }.let { println("Part 2 completed after = $it\n") }
    }

    private fun readToRanges(): List<LongRange> =
        inputToString()
            .split(',')
            .map { rangeString ->
                val (lower, upper) = rangeString.split('-')
                (lower.toLong()..upper.toLong())
            }

    private fun Long.isInvalidP1(): Boolean {
        val (first, last) = toString().cutInHalf()

        return first == last
    }

    private fun Long.isInvalidP2(): Boolean {
        val asString = toString()

        val subsequences = asString.length.getDivisors().dropLast(1).map {
            asString.windowed(it, it)
        }
        return subsequences.any { subsequence -> subsequence.all { it == subsequence.first() } }
    }


    private fun String.cutInHalf(): Pair<String, String> =
        substring(0..< length / 2) to substring(length / 2 ..< length)
}