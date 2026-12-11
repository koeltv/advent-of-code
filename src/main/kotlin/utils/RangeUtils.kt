package utils

import kotlin.math.max
import kotlin.math.min

fun LongRange.length(): Long = last - first + 1

fun LongRange.overlaps(other: LongRange): Boolean {
    return (this intersectedByNullable other)?.let { !it.isEmpty() } ?: false
}

fun LongRange.merge(other: LongRange): LongRange? {
    if (last >= other.first - 1 && first - 1 <= other.last) {
        return min(first, other.first)..max(last, other.last)
    }
    return null
}

fun LongRange.offsetBy(offset: Long): LongRange {
    return first + offset..last + offset
}

infix fun LongRange.intersectedBy(maskRange: LongRange): LongRange {
    return if (maskRange isFullyContainedIn this) maskRange
    else if (this isFullyContainedIn maskRange) this
    else {
        val lower = max(first, maskRange.first)
        val upper = min(last, maskRange.last)
        if (lower > upper) throw IllegalArgumentException() else lower..upper
    }
}

infix fun LongRange.intersectedByNullable(maskRange: LongRange): LongRange? {
    return if (maskRange isFullyContainedIn this) maskRange
    else if (this isFullyContainedIn maskRange) this
    else {
        val lower = max(first, maskRange.first)
        val upper = min(last, maskRange.last)
        if (lower > upper) null else lower..upper
    }
}

fun LongRange.removeAll(other: List<LongRange>): List<LongRange> {
    return other.fold(listOf(this)) { ranges, range ->
        ranges.flatMap { it.remove(range) }
    }
}

fun LongRange.remove(other: LongRange): List<LongRange> {
    return if (this isFullyContainedIn other) emptyList()
    else if (this isFullyOutside other) listOf(this)
    else listOf(
        first until other.first,
        other.last + 1..last,
    ).filter { !it.isEmpty() }
}

infix fun LongRange.isFullyOutside(other: LongRange): Boolean {
    return last < other.first || first > other.last
}

infix fun LongRange.isFullyContainedIn(other: LongRange): Boolean {
    return first >= other.first && last <= other.last
}

fun mergeRanges(ranges: List<LongRange>): List<LongRange> {
    val merged = mutableListOf<LongRange>()
    for (range in ranges.sortedBy { it.first }) {
        if (merged.isEmpty()) {
            merged.add(range)
            continue
        }

        range.merge(merged.last())?.let { merged[merged.lastIndex] = it } ?: merged.add(range)
    }
    return merged.toList()
}