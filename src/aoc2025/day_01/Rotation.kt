package aoc2025.day_01

import aoc2025.day_01.Day1.DIALS_COUNT

sealed class Rotation(val amount: Int) {
    class Left(amount: Int): Rotation(amount)
    class Right(amount: Int): Rotation(amount)

    val value: Int
        get() = when(this) {
            is Left -> -amount
            is Right -> amount
        }

    override fun toString(): String =
        when (this) {
            is Left -> "L$amount"
            is Right -> "R$amount"
        }
}