package aoc2025.day_03

import utils.AocTask
import kotlin.time.measureTime

typealias BatteryBank = String

object Day3: AocTask() {
    override fun executeTask() {
        val batteryBanks = readToList()
        batteryBanks.forEach(::println)

        measureTime {
            val joltageSum = batteryBanks.sumOf { it.maximumSubsequence(2) }
            println("Maximum joltageSum = $joltageSum")
        }.let { println("Part 1 took $it") }

        measureTime {
            val joltageSum = batteryBanks.sumOf { it.maximumSubsequence(12) }
            println("Maximum joltageSum = $joltageSum")
        }.let { println("Part 2 took $it") }
    }

    private fun readToList(): List<BatteryBank> =
        inputToList()

    fun String.maximumSubsequence(k: Int): Long {
        if (this.length < k || k <= 0) return 0

        val result = StringBuilder()
        var currentStartIndex = 0
        val N = this.length

        for (i in 0 until k) {
            val searchEndIndex = N - (k - (i + 1))

            var maxDigit = '0'
            var maxIndex = -1

            for (j in currentStartIndex until searchEndIndex) {
                val digit = this[j]

                if (digit > maxDigit) {
                    maxDigit = digit
                    maxIndex = j
                }

                if (maxDigit == '9') break
            }

            result.append(maxDigit)
            currentStartIndex = maxIndex + 1
        }

        return result.toString().toLong()
    }
}
