package aoc2026.day_05

import utils.AocTask
import utils.extensions.numsInt
import utils.extensions.permutationsWithRepetition

object Day5: AocTask() {
    override fun executeTask() {
        val operations = input.split(" ").map { it.toMicrowaveOperation() }
        measurePart1 {
            val possibleCombinations = operations.permutationsWithRepetition(3)
            val result = possibleCombinations.map { perm ->
                perm.fold(0) { acc, operation ->
                    operation.compute(acc)
                }
            }.distinct().sum()
            println("Result of part1 = $result")

            val replace12 = MicrowaveOperation.Replace(1,2)
            println("Replace12 on 12211221 = ${replace12.compute(12211221)}")
        }

        measurePart2 {
            val possibleResults = mutableSetOf<Int>()
            val buttonPressQueue = mutableListOf(0)
            while (buttonPressQueue.isNotEmpty()) {
                val displayValue = buttonPressQueue.removeFirst()
                for (operation in operations) {
                    val newValue = operation.compute(displayValue)
                    if (newValue in possibleResults) continue
                    if (newValue < 10000) {
                        possibleResults.add(newValue)
                        buttonPressQueue.add(newValue)
                    }
                }
            }

            val result = possibleResults.sum()
            println("Part 2 result = $result")
        }
    }

    private fun String.toMicrowaveOperation(): MicrowaveOperation {
        val contents = drop(1).dropLast(1)
        return when {
            contents.contains("->") ->
                MicrowaveOperation.Replace(
                    contents.first().digitToInt(),
                    contents.last().digitToInt()
                )
            contents.contains('*') -> MicrowaveOperation.Multiply(contents.last().digitToInt())
            contents.contains('/') -> MicrowaveOperation.Divide(contents.last().digitToInt())
            contents == "oct" -> MicrowaveOperation.Oct
            contents == "bksp" -> MicrowaveOperation.Backspace
            else -> MicrowaveOperation.Input(contents.toInt())
        }
    }
}