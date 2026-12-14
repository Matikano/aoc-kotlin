package aoc2026.day_05

import utils.AocTask
import utils.extensions.numsInt
import utils.extensions.permutationsWithRepetition

object Day5: AocTask() {
    override fun executeTask() {
        val operations = input.split(" ").map { it.toMicrowaveOperation() }
        solvePart1 {
            val possibleCombinations = operations.permutationsWithRepetition(3)
            possibleCombinations.map { perm ->
                perm.fold(0) { acc, operation ->
                    operation.compute(acc)
                }
            }.distinct().sum()
        }

        solvePart2 {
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
           possibleResults.sum()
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