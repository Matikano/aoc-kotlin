package aoc2026.day_03

import utils.AocTask
import utils.models.Grid.Companion.toCharGrid
import utils.models.Position

object Day3: AocTask() {

    data class Square(val corners: List<Position>)
    val grid = input.toCharGrid()
    val trees = grid.cells.filter { it.value == '#' }.map { it.position }

    override fun executeTask() {

        val axisSquares = findAxisAlignedSquares(grid.width, grid.height)
        measurePart1 {
            // Part 1
            val result = axisSquares.count { it.corners.all { corner -> corner in trees } }
            println("Found squares = $result")
        }

        measurePart2 {
            // Part 2
            val squares = findAllSquaresWithRotation(grid.width, grid.height) - axisSquares.toSet()
            val result = squares.count { it.corners.all { corner -> corner in trees } }
            println("Found squares = $result")
        }
    }

    fun findAllSquaresWithRotation(width: Int, height: Int): List<Square> {
        if (width < 2 || height < 2) return emptyList()

        val grid = Array(width) { x ->
            Array(height) { y -> Position(x, y) }
        }

        val squares = mutableListOf<Square>()

        for (x1 in 0 until width) {
            for (y1 in 0 until height) {
                val maxDy = height - 1 - y1
                val maxDx = width - 1 - x1

                for (dy in 0..maxDy) {
                    for (dx in 0..maxDx) {
                        if (dx == 0 && dy == 0) continue

                        // Rotate side vector (dx, dy) by +90 degrees -> (-dy, dx)
                        val rotX = -dy
                        val rotY = dx

                        val x2 = x1 + dx
                        val y2 = y1 + dy
                        val x3 = x2 + rotX
                        val y3 = y2 + rotY
                        val x4 = x1 + rotX
                        val y4 = y1 + rotY

                        if (
                            x3 in 0 until width && y3 in 0 until height &&
                            x4 in 0 until width && y4 in 0 until height
                        ) {
                            squares.add(
                                Square(
                                    listOf(
                                        grid[x1][y1],
                                        grid[x2][y2],
                                        grid[x3][y3],
                                        grid[x4][y4]
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }

        return squares
    }

    fun findAxisAlignedSquares(width: Int, height: Int): List<Square> {
        if (width < 2 || height < 2) return emptyList()

        val grid = Array(width) { x ->
            Array(height) { y -> Position(x, y) }
        }

        val squares = mutableListOf<Square>()
        val maxSize = minOf(width, height) - 1

        for (size in 1..maxSize) {
            for (x in 0 until width - size) {
                for (y in 0 until height - size) {
                    squares.add(
                        Square(
                            listOf(
                                grid[x][y],
                                grid[x + size][y],
                                grid[x + size][y + size],
                                grid[x][y + size]
                            )
                        )
                    )
                }
            }
        }

        return squares
    }
}