package utils

class UnionFind<T>(elements: Collection<T>) {

    val parents: MutableMap<T, T> =
        elements.associateBy { it }.toMutableMap()

    val allMerged: Boolean
        get() = parents.entries.all { it == parents.entries.first() }

    fun find(element: T): T {
        require(parents.containsKey(element)) { "Element $element not in the Union-Find structure." }
        val root = parents[element]!!

        if (root == element)
            return element

        parents[element] = find(root)

        return parents[element]!!
    }

    fun union(first: T, second: T): Boolean {
        val firstRoot = find(first)
        val secondRoot = find(second)

        if (firstRoot == secondRoot)
            return false

        parents[firstRoot] = secondRoot
        return true
    }

    fun connected(first: T, second: T): Boolean = find(first) == find(second)

}