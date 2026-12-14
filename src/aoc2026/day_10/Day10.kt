package aoc2026.day_10

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import utils.AocTask
import utils.models.Grid.Companion.toCharGrid

object Day10: AocTask() {


    override fun executeTask() {
        val labyrinthRegions = input.split("\n\n")
            .map { LabyrinthRegion(it.toCharGrid()) }

//        measurePart1 {
//            val result = labyrinthRegions.fold(1L) { acc, region ->
//                acc * region.solveRobotsIndividually()
//            }
//
//            println("Part 1 result = $result")
//        }

        measurePart2 {
            runBlocking {
                val result = coroutineScope {
                    LabyrinthRegion.solveProduct(labyrinthRegions)
                }
                println("Part 2 result = $result")
            }
        }
    }


}