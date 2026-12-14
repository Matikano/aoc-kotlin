package aoc2026.day_02

import utils.AocTask

object Day2: AocTask() {

    val colors = "roygbv".toList()
    val numberOfColors = colors.size

    override fun executeTask() {
        measurePart1 {
            // Part 1
            val result = computeFinalDistance(input.toList())
            println("Part 1 result: $result")
        }

        measurePart2 {
            // Part 2
            val colorDistances = colors.associateWith {
                val index = colors.indexOf(it)
                if (index == 0) numberOfColors
                else index
            }
            val inputSorted = input.toList().sortedByDescending { colorDistances[it] }
            println(inputSorted)
            val result = computeFinalDistance(inputSorted)
            println("Part 2 result: $result")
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