package aoc2026.day_06

import utils.AocTask
import utils.extensions.numsInt
import utils.models.Position
import kotlin.math.sqrt

typealias Distance = Int
typealias ID = Int

object Day6: AocTask() {

    override fun executeTask() {
        val grid = mutableMapOf<Int, MutableSet<Int>>()

        inputToList().forEach { line ->
            val (startString, connections) = line.split('-')
            val start = startString.toInt()
            val destinations = connections.numsInt()
            grid.getOrPut(start) { mutableSetOf() }.addAll(destinations)
            destinations.forEach { destination ->
                grid.getOrPut(destination) { mutableSetOf() } .add(start)
            }
        }

        fun distances(start: ID): Map<ID, Distance> {
            val queue = mutableListOf(start to 0)
            val distances = mutableMapOf(start to 0)
            while (queue.isNotEmpty()) {
                val (currentId, distance) = queue.removeFirst()
                for (destination in grid[currentId]!!) {
                    if (distances.containsKey(destination))
                        continue
                    distances.putIfAbsent(destination, distance + 1)
                    queue.add(destination to distance + 1)
                }
            }
            return distances
        }

        val size = sqrt(grid.size.toDouble()).toInt()
        println("Grid size = ${size}x$size")

        var middle = 0
        val corners = grid.filter { (_, destinations) ->
            destinations.size == 2
        }.keys
        solvePart1 {
            middle = grid.keys
                .find { point ->
                    val distances = distances(point)
                    corners.map { distances[it] }.distinct().size == 1
                }
                ?: error("Did not find solution")
            middle
        }

        solvePart2 {
            val known = mapOf(
                1 to Position(47,30),
                2 to Position(29,59),
                3 to Position(56,35),
            )

            fun findCoords(target: ID, known: Map<ID, Position>): Set<Position> {
                val distancesToKnown = distances(target).filterKeys { it in known.keys }.toSortedMap()
                println("Distances from target to known positions = $distancesToKnown")
                val potentialCoords = mutableSetOf<Position>()
                for (y in 0..100) {
                    for (x in 0..100) {
                        val potential = Position(x, y)
                        if (distancesToKnown.all { (id, distance) ->
                                potential.distance(known[id]!!) == distance
                            }
                        ) potentialCoords.add(potential)
                    }
                }
                println("Potential coords = $potentialCoords")
                return potentialCoords
            }

            findCoords(2026, known)
        }
    }
}