package utils.models

import utils.extensions.numsInt

data class Grid<T>(
    val cells: List<GridCell<T>>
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
        }.sortedBy { it.position }
    )

    fun changeValue(newValue: T, position: Position) {
        get(position)?.also { cell -> cell.value = newValue }
    }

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
                }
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
                }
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
                }
            )
    }
}