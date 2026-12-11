package utils.models

data class GridCell<T>(
    var value: T,
    val position: Position
) {
    override fun toString(): String = "$position: $value"
}