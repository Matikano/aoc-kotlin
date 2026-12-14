package aoc2026.day_04

const val BLANK = '?'

data class Barcode(
    val encoding: String,
) {
    val validCharacters = encoding.filterNot { it == BLANK }
    val distinctCharacters = validCharacters.toList().distinct()

    fun solve(): Int =
        if (distinctCharacters.size < 2) {
            1
        } else {
            (2..encoding.length).first { chunkSize ->
                val chunks = encoding.chunked(chunkSize)
                (0 until chunkSize).all { offset ->
                    chunks.mapNotNull { chunk ->
                        chunk.getOrNull(offset)?.takeUnless { it == BLANK }
                    }.distinct().size <= 1
                }
            }
        }
}
