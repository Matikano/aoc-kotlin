package aoc2025.day_08

import aoc2021.day_19.Position3D
import kotlin.math.sqrt

data class JunctionBox(
    val position3D: Position3D
) {
    infix fun straightLineDistance(other: JunctionBox): Double =
        position3D distance other.position3D
}
