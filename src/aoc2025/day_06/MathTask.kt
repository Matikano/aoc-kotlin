package aoc2025.day_06

import utils.models.Operation

data class MathTask(
    val operation: Operation,
    val operants: List<Operant>
) {
    val initialValue = if (operation is Operation.Add || operation is Operation.Subtract) 0L else 1
    val result: Long = operants.fold(initialValue) { acc, operant -> operation.compute(acc, operant) }
}
