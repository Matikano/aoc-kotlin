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

//        solvePart1 {
//            labyrinthRegions.fold(1L) { acc, region ->
//                acc * region.solveRobotsIndividually()
//            }
//        }

        solvePart2 {
            runBlocking {
                LabyrinthRegion.solveProduct(labyrinthRegions)
            }
        }
    }

}