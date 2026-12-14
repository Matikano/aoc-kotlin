package aoc2026.day_10

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import utils.models.Direction
import utils.models.Grid
import utils.models.Position
import java.util.PriorityQueue

data class LabyrinthRegion(
    val grid: Grid<Char>
) {
    val robots = grid.cells
        .filter { it.value == ROBOT }
        .onEach { robotCell -> grid[robotCell.position]?.value = PATH }

    private class IntState(val cells: IntArray) {
        private val cachedHash: Int = cells.contentHashCode()
        override fun hashCode(): Int = cachedHash
        override fun equals(other: Any?): Boolean =
            other is IntState && cells.contentEquals(other.cells)
    }

    fun solveRobotsSimultaneously(): Int {
        if (robots.isEmpty()) return 0

        // 1. Index all walkable cells to compact Int IDs
        val posToId = HashMap<Position, Int>()
        val idToPos = ArrayList<Position>()
        val shelterIds = HashSet<Int>()

        for (cell in grid.cells) {
            if (cell.value == PATH || cell.value == SHELTER || cell.value == ROBOT) {
                val id = idToPos.size
                posToId[cell.position] = id
                idToPos += cell.position
                if (cell.value == SHELTER) {
                    shelterIds += id
                }
            }
        }

        val cellCount = idToPos.size
        val dirs = Direction.validEntries

        // 2. Precompute O(1) transition table: nextCell[dirIndex][cellId]
        val nextCell = Array(dirs.size) { dIdx ->
            val dir = dirs[dIdx]
            IntArray(cellCount) { id ->
                val target = idToPos[id] + dir
                posToId[target] ?: id
            }
        }

        // 3. Reverse BFS from all shelters to get exact single-robot distance to nearest shelter
        val distToShelter = IntArray(cellCount) { Int.MAX_VALUE }
        val reverseAdj = Array(cellCount) { ArrayList<Int>(4) }
        for (dIdx in dirs.indices) {
            for (fromId in 0 until cellCount) {
                val toId = nextCell[dIdx][fromId]
                if (toId != fromId) {
                    reverseAdj[toId].add(fromId)
                }
            }
        }

        val bfsQueue = ArrayDeque<Int>()
        for (sId in shelterIds) {
            distToShelter[sId] = 0
            bfsQueue.addLast(sId)
        }
        while (bfsQueue.isNotEmpty()) {
            val curr = bfsQueue.removeFirst()
            val nextDist = distToShelter[curr] + 1
            for (prev in reverseAdj[curr]) {
                if (nextDist < distToShelter[prev]) {
                    distToShelter[prev] = nextDist
                    bfsQueue.addLast(prev)
                }
            }
        }

        fun normalize(raw: IntArray): IntState {
            raw.sort()
            // Deduplicate overlapping robots just like Set<Position>
            var uniqueCount = 0
            for (i in raw.indices) {
                if (i == 0 || raw[i] != raw[i - 1]) {
                    raw[uniqueCount++] = raw[i]
                }
            }
            return IntState(if (uniqueCount == raw.size) raw else raw.copyOf(uniqueCount))
        }

        fun heuristic(state: IntState): Int {
            var maxDist = 0
            for (id in state.cells) {
                val d = distToShelter[id]
                if (d == Int.MAX_VALUE) return Int.MAX_VALUE
                if (d > maxDist) maxDist = d
            }
            return maxDist
        }

        val startState = normalize(IntArray(robots.size) { posToId[robots[it].position]!! })
        val startH = heuristic(startState)
        if (startH == 0) return 0
        if (startH == Int.MAX_VALUE) return -1

        // 4. A* search with admissible heuristic h = max(distToShelter[robot])
        val bestG = HashMap<IntState, Int>()
        bestG[startState] = 0

        data class Node(val state: IntState, val g: Int, val f: Int)

        val openSet = PriorityQueue<Node>(compareBy { it.f })
        openSet.add(Node(startState, 0, startH))

        while (openSet.isNotEmpty()) {
            val (current, g, _) = openSet.poll()
            if (g > (bestG[current] ?: Int.MAX_VALUE)) continue

            val nextG = g + 1
            val currentCells = current.cells

            for (dIdx in dirs.indices) {
                val trans = nextCell[dIdx]
                val movedRaw = IntArray(currentCells.size) { i -> trans[currentCells[i]] }
                val movedState = normalize(movedRaw)

                val h = heuristic(movedState)
                if (h == 0) return nextG
                if (h == Int.MAX_VALUE) continue

                val prevBest = bestG[movedState]
                if (prevBest == null || nextG < prevBest) {
                    bestG[movedState] = nextG
                    openSet.add(Node(movedState, nextG, nextG + h))
                }
            }
        }

        return -1
    }

    companion object {
        const val CRYSTAL = '#'
        const val PATH = '.'
        const val SHELTER = 'S'
        const val ROBOT = '@'

        suspend fun solveProduct(regions: List<LabyrinthRegion>): Long = coroutineScope {
            regions
                .map { region ->
                    async(Dispatchers.Default) {
                        region.solveRobotsSimultaneously().toLong()
                    }
                }
                .awaitAll()
                .fold(1L) { acc, steps -> acc * steps }
        }
    }
}