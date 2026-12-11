package aoc2026.day_09

import aoc2026.day_09.GridTile.Companion.toGridTile
import utils.AocTask
import utils.models.Direction
import utils.models.Grid
import utils.models.GridCell
import utils.models.Position

object Day9 : AocTask() {

    private val cardinals = listOf(Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT)

    val grid: Grid<GridTile> = Grid(
        cells = inputToList().flatMapIndexed { rowIndex, line ->
            line.mapIndexed { colIndex, char ->
                val position = Position(colIndex, rowIndex)
                GridCell(char.toGridTile(), position)
            }
        }
    ).also {
        it.print()
        it.cells.sumOf { it.printTime() }.also { println("Print time = $it") }
    }

    fun GridCell<GridTile>.printTime(): Long =
        (1 + position.rowIndex + 1000 * position.colIndex).toLong() * value.printTime

    private class FastBoard(
        val width: Int,
        val height: Int,
        val tiles: Array<GridTile>,
        val totalCircuitTiles: Int
    ) {
        fun indexOf(pos: Position): Int = pos.rowIndex * width + pos.colIndex

        fun inBounds(pos: Position): Boolean =
            pos.colIndex in 0 until width && pos.rowIndex in 0 until height

        operator fun get(pos: Position): GridTile? =
            if (inBounds(pos)) tiles[indexOf(pos)] else null

        fun copy(): FastBoard = FastBoard(width, height, tiles.copyOf(), totalCircuitTiles)

        fun connectedComponent(start: Position): Set<Position> {
            val startTile = this[start] ?: return emptySet()
            if (startTile == GridTile.OBSTRUCTION || startTile == GridTile.DAMAGED) return emptySet()

            val visited = HashSet<Position>()
            val queue = ArrayDeque<Position>()
            visited += start
            queue += start

            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val currTile = this[curr] ?: continue
                for (dir in currTile.openDirections()) {
                    val next = curr + dir
                    if (next in visited || !inBounds(next)) continue
                    val nextTile = this[next] ?: continue
                    if (nextTile != GridTile.OBSTRUCTION &&
                        nextTile != GridTile.DAMAGED &&
                        dir.reversed() in nextTile.openDirections()
                    ) {
                        visited += next
                        queue += next
                    }
                }
            }
            return visited
        }

        fun wouldClosePrematureLoop(pos: Position, pair: Set<Direction>): Boolean {
            val dirs = pair.toList()
            val posA = pos + dirs[0]
            val posB = pos + dirs[1]
            val tileA = this[posA] ?: return false
            val tileB = this[posB] ?: return false

            if (tileA == GridTile.OBSTRUCTION || tileA == GridTile.DAMAGED) return false
            if (tileB == GridTile.OBSTRUCTION || tileB == GridTile.DAMAGED) return false
            if (dirs[0].reversed() !in tileA.openDirections()) return false
            if (dirs[1].reversed() !in tileB.openDirections()) return false

            val comp = connectedComponent(posA)
            if (posB in comp) {
                return (comp.size + 1) != totalCircuitTiles
            }
            return false
        }

        fun analyzeAt(pos: Position): Pair<Set<Direction>, List<Set<Direction>>>? {
            if (this[pos] != GridTile.DAMAGED) return null

            val forced = ArrayList<Direction>(4)
            val possible = ArrayList<Direction>(4)

            for (dir in cardinals) {
                val nPos = pos + dir
                val nTile = this[nPos] ?: continue
                when (nTile) {
                    GridTile.OBSTRUCTION -> Unit
                    GridTile.DAMAGED -> possible += dir
                    else -> {
                        if (dir.reversed() in nTile.openDirections()) {
                            forced += dir
                            possible += dir
                        }
                    }
                }
            }

            if (forced.size > 2 || possible.size < 2) return null

            val validPairs = ArrayList<Set<Direction>>(6)
            for (i in 0 until possible.size - 1) {
                for (j in i + 1 until possible.size) {
                    val pair = setOf(possible[i], possible[j])
                    if (!forced.all { it in pair }) continue
                    if (GridTile.fromDirections(pair) == null) continue
                    if (!wouldClosePrematureLoop(pos, pair)) {
                        validPairs += pair
                    }
                }
            }

            return forced.toSet() to validPairs
        }

        /**
         * Ensures no existing trace component is already an isolated closed loop
         * smaller than `totalCircuitTiles`, and all placed traces can still reach one another
         * through non-obstruction cells.
         */
        fun hasNoDeadComponents(): Boolean {
            val placedPositions = ArrayList<Position>()
            for (r in 0 until height) {
                for (c in 0 until width) {
                    val p = Position(c, r)
                    val t = this[p]
                    if (t != null && t != GridTile.OBSTRUCTION && t != GridTile.DAMAGED) {
                        placedPositions += p
                    }
                }
            }
            if (placedPositions.isEmpty()) return true

            // Check that no existing component is already closed unless it's the whole circuit
            val seen = HashSet<Position>()
            for (p in placedPositions) {
                if (p in seen) continue
                val comp = connectedComponent(p)
                seen += comp

                // A component is closed if every open port of every tile in comp connects to another tile in comp
                val isClosed = comp.all { cellPos ->
                    val tile = this[cellPos] ?: return@all false
                    tile.openDirections().all { dir ->
                        val next = cellPos + dir
                        val nextTile = this[next]
                        next in comp && nextTile != null && dir.reversed() in nextTile.openDirections()
                    }
                }
                if (isClosed && comp.size != totalCircuitTiles) {
                    return false
                }
            }

            // Check that all placed trace tiles can reach each other if all DAMAGED tiles were open
            val firstPlaced = placedPositions.first()
            val reachable = HashSet<Position>()
            val queue = ArrayDeque<Position>()
            reachable += firstPlaced
            queue += firstPlaced

            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                for (dir in cardinals) {
                    val next = curr + dir
                    if (next in reachable || !inBounds(next)) continue
                    val nextTile = this[next] ?: continue
                    if (nextTile != GridTile.OBSTRUCTION) {
                        reachable += next
                        queue += next
                    }
                }
            }

            return placedPositions.all { it in reachable }
        }

        fun propagate(): Boolean {
            while (true) {
                var changed = false
                for (r in 0 until height) {
                    for (c in 0 until width) {
                        val pos = Position(c, r)
                        if (this[pos] != GridTile.DAMAGED) continue

                        val (forced, validPairs) = analyzeAt(pos) ?: return false
                        if (validPairs.isEmpty()) return false

                        val chosenPair = when {
                            forced.size == 2 -> forced.takeIf { GridTile.fromDirections(it) != null && it in validPairs }
                            validPairs.size == 1 -> validPairs.single()
                            else -> null
                        }

                        if (chosenPair != null) {
                            val tile = GridTile.fromDirections(chosenPair) ?: return false
                            tiles[indexOf(pos)] = tile
                            changed = true
                        }
                    }
                }
                if (!changed) {
                    return hasNoDeadComponents()
                }
            }
        }

        fun isSingleClosedCircuit(): Boolean {
            if (tiles.any { it == GridTile.DAMAGED }) return false
            var start: Position? = null
            for (r in 0 until height) {
                for (c in 0 until width) {
                    val p = Position(c, r)
                    val t = this[p]
                    if (t != null && t != GridTile.OBSTRUCTION) {
                        start = p
                        break
                    }
                }
                if (start != null) break
            }
            val startPos = start ?: return false

            val visited = HashSet<Position>()
            val queue = ArrayDeque<Position>()
            visited += startPos
            queue += startPos

            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val currTile = this[curr] ?: return false
                val openDirs = currTile.openDirections()
                if (openDirs.size != 2) return false

                for (dir in openDirs) {
                    val next = curr + dir
                    if (!inBounds(next)) return false
                    val nextTile = this[next] ?: return false
                    if (nextTile == GridTile.OBSTRUCTION || nextTile == GridTile.DAMAGED) return false
                    if (dir.reversed() !in nextTile.openDirections()) return false
                    if (next !in visited) {
                        visited += next
                        queue += next
                    }
                }
            }

            return visited.size == totalCircuitTiles
        }
    }

    private fun solveBoard(board: FastBoard, statesExplored: LongArray): FastBoard? {
        statesExplored[0]++
        if (statesExplored[0] % 250_000L == 0L) {
            println("Explored ${statesExplored[0]} states...")
        }

        val working = board.copy()
        if (!working.propagate()) return null

        val damagedPositions = ArrayList<Position>()
        for (r in 0 until working.height) {
            for (c in 0 until working.width) {
                val p = Position(c, r)
                if (working[p] == GridTile.DAMAGED) {
                    damagedPositions += p
                }
            }
        }

        if (damagedPositions.isEmpty()) {
            return if (working.isSingleClosedCircuit()) working else null
        }

        // Prefer DAMAGED cells adjacent to known traces first, and with fewest valid options
        var bestPos: Position? = null
        var bestPairs: List<Set<Direction>>? = null

        for (pos in damagedPositions) {
            val (_, validPairs) = working.analyzeAt(pos) ?: return null
            if (validPairs.isEmpty()) return null
            if (bestPairs == null || validPairs.size < bestPairs.size) {
                bestPos = pos
                bestPairs = validPairs
                if (bestPairs.size == 2) break
            }
        }

        val target = bestPos ?: return null
        val candidates = bestPairs ?: return null

        for (pair in candidates) {
            val tile = GridTile.fromDirections(pair) ?: continue
            val nextBoard = working.copy()
            nextBoard.tiles[nextBoard.indexOf(target)] = tile
            val solved = solveBoard(nextBoard, statesExplored)
            if (solved != null) return solved
        }

        return null
    }

    fun Grid<GridTile>.fixDamagedTiles() {
        val width = this.width
        val height = this.height
        val arr = Array(width * height) { GridTile.OBSTRUCTION }
        for (cell in cells) {
            arr[cell.position.rowIndex * width + cell.position.colIndex] = cell.value
        }
        val totalCircuit = arr.count { it != GridTile.OBSTRUCTION }
        val statesExplored = longArrayOf(0L)

        val solved = solveBoard(FastBoard(width, height, arr, totalCircuit), statesExplored)
            ?: error("No valid single closed circuit found")

        println("Solved after exploring ${statesExplored[0]} states")
        for (cell in cells) {
            cell.value = solved.tiles[cell.position.rowIndex * width + cell.position.colIndex]
        }
    }

    override fun executeTask() {
        measurePart2 {
            grid.fixDamagedTiles()
            println("Fixed grid")
            grid.print()

            val totalPrintTime = grid.cells.sumOf { it.printTime() }
            println("Part 2 result, total printTime = $totalPrintTime")
        }
    }
}