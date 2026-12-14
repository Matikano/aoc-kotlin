package aoc2026.day_07

class UnionFind(ids: Iterable<ID>) {
    private val parent = ids.associateWith { it }.toMutableMap()

    fun find(x: ID): ID {
        var curr = x
        while (parent[curr] != curr) {
            val next = parent[curr]!!
            val grandParent = parent[next]!!
            parent[curr] = grandParent
            curr = grandParent
        }
        return curr
    }

    fun union(a: ID, b: ID) {
        val rootA = find(a)
        val rootB = find(b)
        if (rootA != rootB) {
            parent[rootB] = rootA
        }
    }
}