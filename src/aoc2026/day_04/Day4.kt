package aoc2026.day_04

import utils.AocTask

object Day4: AocTask() {

    override fun executeTask() {
        val barcodes = inputToList().map(::Barcode)

        solvePart1 {
            // Part 1
            barcodes.sumOf { it.solve() }
        }

        solvePart2 {
            // Part 2
            Barcode(barcodes.joinToString("") { it.encoding }).solve()
        }
    }
}