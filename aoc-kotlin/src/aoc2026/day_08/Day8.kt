package aoc2026.day_08

import aoc2021.day_01.Day1.inputToList
import utils.AocTask
import java.math.BigInteger

object Day8: AocTask() {

    val passwordSolver = inputToList().toPasswordSolver()

    override fun executeTask() {
        println("Parsed password solver = $passwordSolver")
        measurePart1 {
            val password = passwordSolver.solve()
            println("Solved password for part 1 = $password")
        }

        measurePart2 {
            val password = passwordSolver.solve(100000000000000)
            println("Solved password for part 2 = $password")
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