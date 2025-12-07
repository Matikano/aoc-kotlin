package aoc2025.day_07

import aoc2025.day_07.TachyonManifoldDiagram.Companion.SPACE
import aoc2025.day_07.TachyonManifoldDiagram.Companion.SPLITTER
import aoc2025.day_07.TachyonManifoldDiagram.Companion.START
import utils.abstractions.RecursiveMemo1
import utils.models.Direction
import utils.models.Grid
import utils.models.Position

data class TachyonManifoldBeamTimelinesSolver(
    private val grid: Grid<Char>
): RecursiveMemo1<Position, Long>() {
    override fun MutableMap<Position, Long>.recurse(position: Position): Long = getOrPut(position) {
        if (position.rowIndex >= grid.height) 1L
        else when(grid[position]!!.value) {
            SPACE, START -> recurse(position + Direction.DOWN)
            SPLITTER -> recurse(position + Direction.LEFT) + recurse(position + Direction.RIGHT)
            else -> throw IllegalArgumentException("Unexpected char = ${grid[position]?.value} on position = $position")
        }
    }
}

