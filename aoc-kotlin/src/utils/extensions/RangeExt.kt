package utils.extensions

import kotlin.math.max
import kotlin.math.min

val IntRange.length: Int
    get() = last - first + 1

val IntRange.isValid: Boolean
    get() = !isEmpty()

infix fun IntRange.overlaps(other: IntRange): Boolean =
        min(last, other.last) >= max(first, other.first)

operator fun IntRange.contains(other: IntRange): Boolean =
    other.start in this && other.last in this

val LongRange.length: Long
    get() = last - first + 1

val LongRange.isValid: Boolean
    get() = !isEmpty()

infix fun LongRange.overlaps(other: LongRange): Boolean =
    min(last, other.last) >= max(first, other.first)

operator fun LongRange.contains(other: LongRange): Boolean =
    other.start in this && other.last in this

operator fun LongRange.plus(other: LongRange): LongRange? =
    if (overlaps(other))
        LongRange(min(first, other.first), max(last, other.last))
    else null
