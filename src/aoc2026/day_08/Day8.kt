package aoc2026.day_08

import aoc2021.day_01.Day1.inputToList
import utils.AocTask
import java.math.BigInteger

object Day8: AocTask() {

    val passwordSolver = inputToList().toPasswordSolver()

    override fun executeTask() {
        solvePart1 {
            passwordSolver.solve()
        }

        solvePart2 {
            passwordSolver.solve(100000000000000)
        }
    }

    fun List<String>.toPasswordSolver(): PasswordSolver {
        val splits = map { it.split(" ").last() }
        val (seed, startIndex, length) = splits
        return PasswordSolver(
            seed = seed,
            startIndex = startIndex.toInt(),
            length = length.toInt()
        )
    }
}