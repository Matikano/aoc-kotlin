package aoc2025.day_06

import utils.AocTask
import utils.extensions.numsLong
import utils.extensions.transpose
import utils.models.Operation.Companion.toOperation
import kotlin.collections.windowed
import kotlin.math.log10

typealias Operant = Long

object Day6: AocTask() {

    override fun executeTask() {

        val list = inputToList()
        val numbers = list.dropLast(1)
        println(numbers.transpose().map { it.trim() }.filter { it.isNotEmpty() }.map { it.toLong() })

        measurePart1 {
            val listOfTasks = toListOfTasksP1()
            listOfTasks.let(::println)
            println("Sum of math tasks result = ${listOfTasks.sumOf { it.result }}")
        }

        measurePart2 {
            val listOfTasks = toListOfTasksP2()
            listOfTasks.let(::println)
            println("Sum of math tasks result = ${listOfTasks.sumOf { it.result }}")
        }
    }

    fun toListOfTasksP1(): List<MathTask> {
        val inputList = inputToList()
        val numbersList = inputList.dropLast(1).map { it.numsLong() }.transpose()
        val operations = inputList.last().split(Regex(" +")).filter { it.isNotEmpty() }.map { it.toOperation() }
        return numbersList.mapIndexed { index, operants ->
            MathTask(
                operants = operants,
                operation = operations[index]
            )
        }
    }

    fun toListOfTasksP2(): List<MathTask> {
        val inputList = inputToList()
        val numbers = inputList.dropLast(1)
        val numbersListP1 = numbers.map { it.numsLong() }.transpose()
        val numbersList = numbers.transpose().map { it.trim() }.filter { it.isNotEmpty() }.map { it.toLong() }
        val operations = inputList.last().split(Regex(" +")).filter { it.isNotEmpty() }.map { it.toOperation() }
        return buildList {
            var index = 0
            operations.forEachIndexed { i, operation ->
                val indexIncrement = (log10(numbersListP1[i].max().toFloat())).toInt() + 1
                add(
                    MathTask(
                        operation = operation,
                        operants = numbersList.subList(index, index + indexIncrement)
                    )
                )
                index += indexIncrement
            }
        }
    }
}