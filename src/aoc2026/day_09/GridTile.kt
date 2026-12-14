package aoc2026.day_09

import utils.models.Direction

enum class GridTile(val printTime: Int) {
    OBSTRUCTION(0),
    DAMAGED(0),
    VERTICAL(2),
    HORIZONTAL(3),
    CORNER_TOP_LEFT(5),
    CORNER_TOP_RIGHT(7),
    CORNER_BOTTOM_LEFT(11),
    CORNER_BOTTOM_RIGHT(13);

    fun openDirections(): Set<Direction> = when (this) {
        VERTICAL -> setOf(Direction.UP, Direction.DOWN)
        HORIZONTAL -> setOf(Direction.LEFT, Direction.RIGHT)
        CORNER_TOP_LEFT -> setOf(Direction.DOWN, Direction.RIGHT)
        CORNER_TOP_RIGHT -> setOf(Direction.DOWN, Direction.LEFT)
        CORNER_BOTTOM_LEFT -> setOf(Direction.UP, Direction.RIGHT)
        CORNER_BOTTOM_RIGHT -> setOf(Direction.UP, Direction.LEFT)
        OBSTRUCTION, DAMAGED -> emptySet()
    }

    override fun toString(): String =
        when (this) {
            OBSTRUCTION -> "#"
            DAMAGED -> "."
            VERTICAL -> "|"
            HORIZONTAL -> "-"
            CORNER_TOP_LEFT -> "F"
            CORNER_TOP_RIGHT -> "7"
            CORNER_BOTTOM_LEFT -> "L"
            CORNER_BOTTOM_RIGHT -> "J"
        }

    companion object {
        fun Char.toGridTile(): GridTile =
            when (this) {
                '#' -> OBSTRUCTION
                '.' -> DAMAGED
                '|' -> VERTICAL
                '-' -> HORIZONTAL
                'F' -> CORNER_TOP_LEFT
                '7' -> CORNER_TOP_RIGHT
                'L' -> CORNER_BOTTOM_LEFT
                'J' -> CORNER_BOTTOM_RIGHT
                else -> throw IllegalArgumentException("Invalid grid tile $this")
            }

        fun fromDirections(dirs: Set<Direction>): GridTile? = when (dirs) {
            setOf(Direction.UP, Direction.DOWN) -> VERTICAL
            setOf(Direction.LEFT, Direction.RIGHT) -> HORIZONTAL
            setOf(Direction.DOWN, Direction.RIGHT) -> CORNER_TOP_LEFT
            setOf(Direction.DOWN, Direction.LEFT) -> CORNER_TOP_RIGHT
            setOf(Direction.UP, Direction.RIGHT) -> CORNER_BOTTOM_LEFT
            setOf(Direction.UP, Direction.LEFT) -> CORNER_BOTTOM_RIGHT
            else -> null
        }
    }
}