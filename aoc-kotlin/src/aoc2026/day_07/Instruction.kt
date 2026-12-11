package aoc2026.day_07

import utils.models.Position

typealias ID = String

sealed interface Instruction {
    data class At(val position: Position) : Instruction
    data class From(val other: ID, val delta: Position) : Instruction
    data class Between (val one: ID, val another: ID) : Instruction
}