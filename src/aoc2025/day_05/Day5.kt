package aoc2025.day_05

import utils.AocTask
import utils.extensions.length
import utils.extensions.overlaps
import utils.extensions.plus
import utils.extensions.uniquePairs

typealias ID = Long

object Day5: AocTask() {

    override fun executeTask() {
        val (ranges, ids) = readToRangesAndIds()

        measurePart1 {
            val freshCount = ids.count { it.isFresh(ranges) }
            println("Number of fresh ingredients = $freshCount")
        }

        measurePart2 {
            val reduced = ranges.reduceOverlaps()
            println("Number of fresh ingredients = ${reduced.sumOf { it.length }}")
        }
    }

    fun readToRangesAndIds(): Pair<List<LongRange>, List<ID>> {
        val (rangesString, idsString) = inputToString().split("\n\n")
        val ranges = rangesString.lines().map {
            val (lower, upper) = it.split('-')
            lower.toLong()..upper.toLong()
        }
        val ids = idsString.lines().map { it.toLong() }
        return ranges to ids
    }

    fun ID.isFresh(ranges: List<LongRange>): Boolean = ranges.any { it.contains(this) }

    fun List<LongRange>.reduceOverlaps(): List<LongRange> {
        if (isEmpty())
            return emptyList()

        val sortedRanges = sortedBy { it.first }

        return sortedRanges
            .drop(1)
            .fold(mutableListOf(sortedRanges.first())) { acc, nextRange ->
                val newRange = (acc.last() + nextRange)
                    ?.also { acc.removeAt(acc.lastIndex) }
                    ?: nextRange
                acc.apply {
                    add(newRange)
                }
            }
    }
}
