package aoc2025.day_01

import utils.AocTask
import utils.extensions.numsInt
import kotlin.math.absoluteValue
import kotlin.math.sign
import kotlin.time.measureTime

object Day1: AocTask() {

    private val dials = (0..99).toList()
    val DIALS_COUNT = dials.size
    private var currentValue = 50
    private var zeroStops = 0
    private var zeroClicks = 0

    override fun executeTask() {
        val rotations = readToList()
        rotations.forEach(::println)

        rotations.map { it.value }
            .forEachIndexed { index, value ->
                repeat(value.absoluteValue) {
                    currentValue = (if (value > 0) currentValue + 1 else currentValue - 1 + DIALS_COUNT) % DIALS_COUNT
                    if (currentValue == 0)
                        zeroClicks++
                }

                if (currentValue == 0)
                    zeroStops++
            }


        measureTime {
            // Part1
            println("Password is $zeroStops")
        }

        measureTime {
            println("Valid password is $zeroClicks")
        }
    }

    private fun String.toRotation(): Rotation =
         when (first()) {
            'R' -> Rotation.Right(drop(1).toInt())
            'L' -> Rotation.Left(drop(1).toInt())
            else -> throw IllegalArgumentException("Unexpected rotation direction")
        }

    private fun readToList(): List<Rotation> =
        inputToList().map { it.toRotation() }
}