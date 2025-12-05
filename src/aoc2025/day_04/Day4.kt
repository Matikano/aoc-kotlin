package aoc2025.day_04

import aoc2025.day_04.Day4.Grid.Companion.toCharGrid
import aoc2025.day_04.Day4.accessibleCount
import utils.AocTask
import utils.extensions.numsInt
import utils.models.GridCell
import utils.models.Position
import kotlin.collections.toMutableList
import kotlin.time.measureTime


object Day4: AocTask() {
    override fun executeTask() {
        val grid = inputToString().toCharGrid()
        measureTime {
            println("Access count = ${grid.accessibleCount()}")
        }.let { println("Part 1 took $it") }

        measureTime {
            var currentGrid = grid
            var removedCount = 0
            while (true) {
                val initialRemovedCount = removedCount
                currentGrid.cells.forEach {
                    if (it.isAccessible(currentGrid)) {
                        currentGrid.replace('.', it.position)
                        removedCount++
                    }
                }
                if (initialRemovedCount == removedCount) break
            }

            println("Removed rolls = $removedCount")
        }.let { println("Part 2 took $it") }
    }

    private fun Grid<Char>.accessibleCount(): Int =
        cells.count { it.isAccessible(this) }

    private fun GridCell<Char>.isAccessible(grid: Grid<Char>): Boolean =
        value == '@' && position.adjacents.count { grid[it]?.value == '@' } < 4

    private data class Grid<T>(
        val cells: MutableList<GridCell<T>>
    ) {
        val width: Int
            get() = cells.maxOf { it.position.colIndex } + 1

        val height: Int
            get() = cells.maxOf { it.position.rowIndex } + 1

        fun isInBounds(position: Position): Boolean =
            with(position) {
                colIndex in 0 .. cells.maxOf { it.position.colIndex } &&
                        rowIndex in 0 .. cells.maxOf { it.position.rowIndex }
            }

        operator fun get(position: Position): GridCell<T>? =
            cells.firstOrNull { it.position == position }

        fun positionOf(value: T): Position =
            cells.first { it.value == value }.position

        fun print() = forEachRow { row ->
            println(row.joinToString("") { it.value.toString() })
        }

        fun replace(value: T, position: Position) =
            cells.indexOfFirst { it.position == position }.let {
                cells[it] = cells[it].copy(value = value)
            }

        inline fun forEachRow(action: (List<GridCell<T>>) -> Unit) =
            (cells.minOf { it.position.rowIndex } .. cells.maxOf { it.position.rowIndex })
                .forEach { rowIndex ->
                    action(cells.filter { it.position.rowIndex == rowIndex })
                }

        inline fun forEachRowIndexed(action: (Int, List<GridCell<T>>) -> Unit) =
            cells.windowed(
                size = width,
                step = width
            ).forEachIndexed(action)

        fun transpose(): Grid<T> = copy(
            cells = cells.map { cell ->
                cell.copy(
                    position = cell.position.reversed()
                )
            }.sortedBy { it.position }.toMutableList()
        )

        companion object {
            fun String.toCharGrid(): Grid<Char> =
                Grid(
                    cells = lines().flatMapIndexed { rowIndex, row ->
                        row.mapIndexed { colIndex, char ->
                            GridCell(
                                position = Position(colIndex, rowIndex),
                                value = char
                            )
                        }
                    }.toMutableList()
                )

            fun String.toIntGrid(): Grid<Int> =
                Grid(
                    cells = lines().flatMapIndexed { rowIndex, row ->
                        row.numsInt().mapIndexed { colIndex, value ->
                            GridCell(
                                position = Position(colIndex, rowIndex),
                                value = value
                            )
                        }
                    }.toMutableList()
                )

            fun String.toDigitGrid(): Grid<Int> =
                Grid(
                    cells = lines().flatMapIndexed { rowIndex, row ->
                        row.mapIndexed { colIndex, char ->
                            GridCell(
                                position = Position(colIndex, rowIndex),
                                value = char.digitToInt()
                            )
                        }
                    }.toMutableList()
                )
        }
    }
}
