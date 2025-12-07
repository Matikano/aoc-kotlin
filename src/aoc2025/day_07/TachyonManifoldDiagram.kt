package aoc2025.day_07

import utils.models.Direction
import utils.models.Grid
import utils.models.Position

data class TachyonManifoldDiagram(
    val grid: Grid<Char>
) {
    private val tachyonManifoldBeamTimelinesSolver = TachyonManifoldBeamTimelinesSolver(grid)

    val startPosition: Position
        get() = grid.cells.first { it.value == START }.position

    val splitterPositions: Set<Position>
        get() = grid.cells.filter { it.value == SPLITTER }.map { it.position }.toSet()

    fun solvePart1(): Int {
        val beamsQueue = ArrayDeque<Position>()

        beamsQueue.addFirst(startPosition + Direction.DOWN)
        val seenBeamPositions = mutableSetOf<Position>()
        var hitSplittersCount = 0
        while (beamsQueue.isNotEmpty()) {
            val current = beamsQueue.removeFirst()
            seenBeamPositions.add(current)
            val nextPosition = current + Direction.DOWN


            if (!grid.isInBounds(nextPosition))
                continue
            if (grid[nextPosition]!!.value == SPLITTER) {
                listOf(
                    nextPosition + Direction.LEFT,
                    nextPosition + Direction.RIGHT,
                ).filter { grid.isInBounds(it) }
                    .forEach {
                        if (!beamsQueue.contains(it))
                            beamsQueue.add(it)
                    }
                hitSplittersCount++
            } else {
                if (!beamsQueue.contains(nextPosition))
                    beamsQueue.add(nextPosition)
            }
        }


        return hitSplittersCount
    }

    fun solvePart2(): Long = tachyonManifoldBeamTimelinesSolver(startPosition)

    companion object {
        const val START = 'S'
        const val SPLITTER = '^'
        const val BEAM = '|'
        const val SPACE = '.'
    }
}
