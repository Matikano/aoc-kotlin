package aoc2026.day_04

import utils.extensions.permutationsWithRepetition

const val BLANK = '?'

typealias Instruction = String

data class Barcode(
    val encoding: String,
) {
    val validCharacters = encoding.filterNot { it == BLANK }
    val distinctCharacters = validCharacters.toList().distinct()

    val availableInstructions: List<Instruction> by lazy {
        distinctCharacters.permutationsWithAllChars(encoding.length).sortedBy { it.length }
    }

    fun solve(): Int =
        when {
            distinctCharacters.size < 2 -> 1
            else -> {
                var result = encoding.length

                availableInstructions.forEach { instruction ->
                    val expanded = instruction.expandToEncodingLength()
                    val zipped = encoding.zip(expanded).filterNot { it.first == BLANK }
                    if (zipped.all { it.first == it.second }) {
                        result = instruction.length
                        return result
                    }
                }

                result
            }
        }


    fun Instruction.expandToEncodingLength(): String {
        val builder = StringBuilder(this)
        while (builder.length < encoding.length)
            builder.append(this)
        return builder.toString().take(encoding.length)
    }

    fun String.toCharIndexMap() =
        mapIndexed { index, ch -> ch to index }.toMap()

    fun List<Char>.permutationsWithAllChars(maxSize: Int): List<String> {
        if (maxSize < size || isEmpty()) return emptyList()

        val results = mutableListOf<String>()
        val current = CharArray(maxSize)
        val counts = IntArray(size)

        fun backtrack(index: Int, targetLength: Int, distinctUsed: Int) {
            // Pruning: stop if remaining slots are fewer than unused characters
            val remainingSlots = targetLength - index
            val missingChars = size - distinctUsed
            if (remainingSlots < missingChars) return

            // Base case: reached target length and all characters are used
            if (index == targetLength) {
                results.add(String(current, 0, targetLength))
                return
            }

            for (i in indices) {
                val isNewChar = counts[i] == 0
                counts[i]++
                current[index] = this[i]

                backtrack(
                    index = index + 1,
                    targetLength = targetLength,
                    distinctUsed = if (isNewChar) distinctUsed + 1 else distinctUsed
                )

                counts[i]--
            }
        }

        // Generate strings for every valid length from chars.size up to maxSize
        for (length in size..maxSize) {
            backtrack(index = 0, targetLength = length, distinctUsed = 0)
        }

        return results
    }
}
