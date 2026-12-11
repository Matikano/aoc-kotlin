package aoc2025.day_07

import utils.AocTask
import utils.models.Grid.Companion.toCharGrid

object Day7: AocTask() {

    override fun executeTask() {
        val tachyonManifoldDiagram = TachyonManifoldDiagram(inputToString().toCharGrid())

        measurePart1 {
            val splittersHit= tachyonManifoldDiagram.solvePart1()
            println("Number of hit splitters = $splittersHit")
        }

        measurePart2 {
            val timelines = tachyonManifoldDiagram.solvePart2()
            println("Number of timelines = $timelines")
        }
    }
}