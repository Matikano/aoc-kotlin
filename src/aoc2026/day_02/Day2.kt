package aoc2026.day_02

import utils.AocTask

object Day2: AocTask() {

    val colors = "roygbv".toList()
    val numberOfColors = colors.size

    override fun executeTask() {
        solvePart1 {
            // Part 1
            computeFinalDistance(input.toList())
        }

        solvePart2 {
            // Part 2
            val colorDistances = colors.associateWith {
                val index = colors.indexOf(it)
                if (index == 0) numberOfColors
                else index
            }
            val inputSorted = input.toList().sortedByDescending { colorDistances[it] }
            computeFinalDistance(inputSorted)
        }
    }

    fun computeFinalDistance(instructions: List<Char>): Int {
        var result = 0
        var index = 0
        instructions.forEach { color ->
            result++
            while (colors[++index % numberOfColors] != color)
                result++
        }
        return result
    }
}