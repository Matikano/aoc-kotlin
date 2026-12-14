package aoc2026.day_07

import aoc2026.day_07.Instruction.At
import aoc2026.day_07.Instruction.Between
import aoc2026.day_07.Instruction.From
import utils.AocTask
import utils.extensions.findCycle
import utils.extensions.numsInt
import utils.extensions.tail
import utils.models.Position

object Day7: AocTask() {

    private const val SHOVEL = "SHOVEL"
    private const val INSTR_AT = "at"
    private const val INSTR_FROM = "from"
    private const val INSTR_BETWEEN = "between"

    val instructions = inputToList().map {
        it.toInstruction()
    }.groupBy ({it.first}, {it.second})
        .also { println("Instructions $it") }

    override fun executeTask() {
        measurePart1 {
            val result = resolveWithUnionFind(SHOVEL, instructions)
                ?: error("Could not find position of SHOVEL")

            println("Position of $SHOVEL = $result")
        }

        measurePart2 {
            val result = resolveWithUnionFind("X", instructions)
                ?: error("Could not find position of X")

            println("Position of X = $result")
        }
    }

    private fun String.toInstruction(): Pair<ID, Instruction> {
        val split = split(" ")
        val id = split.first()
        return id to when  {
            contains(INSTR_AT) -> split.last().numsInt().let { (col, row) -> Instruction.At(Position(col, row)) }
            contains(INSTR_FROM) -> split[2].split(",").map {
                val value = it.tail().toInt()
                if (it.contains('-')) -1 * value
                else value
            }.let { (col, row) ->
                Instruction.From(
                    other = split.last(),
                    delta = Position(col, row)
                )
            }
            contains(INSTR_BETWEEN) -> Instruction.Between(
                one = split[3],
                another = split.last()
            )
            else -> throw Exception("Unknown operation")
        }
    }

    fun resolveWithUnionFind(
        targetId: ID,
        instructionsById: Map<ID, List<Instruction>>
    ): Position {
        val allIds = buildSet {
            add(targetId)
            addAll(instructionsById.keys)
            for (list in instructionsById.values) {
                for (inst in list) {
                    when (inst) {
                        is At -> Unit
                        is From -> add(inst.other)
                        is Between -> {
                            add(inst.one)
                            add(inst.another)
                        }
                    }
                }
            }
        }

        val uf = UnionFind(allIds)

        // Group IDs that share an identical instruction
        val idsByInstruction = mutableMapOf<Instruction, MutableList<ID>>()
        for ((id, list) in instructionsById) {
            for (inst in list) {
                idsByInstruction.getOrPut(inst) { mutableListOf() }.add(id)
            }
        }

        for (sameInstIds in idsByInstruction.values) {
            val first = sameInstIds.first()
            for (i in 1 until sameInstIds.size) {
                uf.union(first, sameInstIds[i])
            }
        }

        // Collect all instructions belonging to each component root
        val instructionsByRoot = mutableMapOf<ID, MutableList<Instruction>>()
        for ((id, list) in instructionsById) {
            instructionsByRoot.getOrPut(uf.find(id)) { mutableListOf() }.addAll(list)
        }

        val memo = mutableMapOf<ID, Position>()
        val visitingRoots = mutableSetOf<ID>()

        fun resolveRoot(root: ID): Position? {
            memo[root]?.let { return it }
            if (!visitingRoots.add(root)) return null // cycle between equivalent components

            return try {
                val candidates = instructionsByRoot[root].orEmpty()
                for (inst in candidates) {
                    val pos = when (inst) {
                        is Instruction.At -> inst.position
                        is Instruction.From -> {
                            val depRoot = uf.find(inst.other)
                            resolveRoot(depRoot)?.plus(inst.delta)
                        }
                        is Instruction.Between -> {
                            val firstRoot = uf.find(inst.one)
                            val secondRoot = uf.find(inst.another)
                            val p1 = resolveRoot(firstRoot)
                            val p2 = resolveRoot(secondRoot)
                            if (p1 != null && p2 != null) p1 between p2 else null
                        }
                    }
                    if (pos != null) {
                        memo[root] = pos
                        return pos
                    }
                }
                null
            } finally {
                visitingRoots.remove(root)
            }
        }

        return resolveRoot(uf.find(targetId))
            ?: error("Could not resolve position for $targetId")
    }

}