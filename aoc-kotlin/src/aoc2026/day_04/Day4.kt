package aoc2026.day_04

import utils.AocTask

object Day4: AocTask() {

    override fun executeTask() {
        val barcodes = inputToList().map(::Barcode)

        measurePart1 {
            // Part 1
            val sum = barcodes.sumOf { it.solve() }
            println("Part 1 sum = $sum")
        }

        measurePart2 {
            // Part 2
            val barcode = Barcode(barcodes.joinToString("") { it.encoding })
            println("Part 2 barcode = $barcode")
        }
    }
}