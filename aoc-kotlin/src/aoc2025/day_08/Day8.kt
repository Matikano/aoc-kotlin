package aoc2025.day_08

import aoc2021.day_19.Position3D
import utils.AocTask
import utils.UnionFind
import utils.extensions.contains
import utils.extensions.numsInt
import utils.extensions.uniquePairs

object Day8: AocTask() {

    private const val CONNECTION_LIMIT_TEST = 10
    private const val CONNECTION_LIMIT = 1000

    override fun executeTask() {
        val boxes = toJunctionBoxList()
        measurePart1 {
            val result = boxes.solveP1(CONNECTION_LIMIT)

            println("Part1 result = $result")
        }

        measurePart1 {
            val result = boxes.solveP2()

            println("Part2 result = $result")
        }
    }

    fun toJunctionBoxList(): List<JunctionBox> = inputToList().map { line ->
        val coordinates = line.numsInt()
        JunctionBox(
            Position3D(
                x = coordinates[0],
                y = coordinates[1],
                z = coordinates[2],
            )
        )
    }

    fun List<JunctionBox>.solveP1(
        connectionsLimit: Int
    ): Long  {
        val distances = uniquePairs().sortedBy { (first, second) ->
            first straightLineDistance second
        }

        var connectionsCount = 0
        val unionFind = UnionFind(this)
        distances.forEach { pair ->
            if (connectionsCount >= connectionsLimit)
                return@forEach
            val (first, second) = pair
            unionFind.union(first, second)
            connectionsCount++
        }
        val sizes = mutableMapOf<JunctionBox, Int>()
        forEach { box ->
            val root = unionFind.find(box)
            sizes[root] = sizes.getOrDefault(root, 0) + 1
        }

        return sizes.values.sorted().takeLast(3).fold(1) { acc, value -> acc * value }
    }

    fun List<JunctionBox>.solveP2(): Long  {
        val distances = uniquePairs().sortedBy { (first, second) ->
            first straightLineDistance second
        }

        val unionFind = UnionFind(this)
        var circuitsCount = size
        distances.forEach { pair ->
            val (first, second) = pair
            if (unionFind.union(first, second))
                circuitsCount--
            if (circuitsCount == 1)
                return first.position3D.x.toLong() * second.position3D.x
        }
        return 0
    }

}