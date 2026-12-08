package net.egork.geometry

import net.egork.generated.collections.comparator.IntComparator
import net.egork.misc.sort

/**
 * Exact comparison of the directions `(x1, y1)` and `(x2, y2)` by polar angle in `(-pi, pi]`, the way `atan2`
 * orders them, without floating point; the origin counts as angle 0. Returns negative, zero (same direction) or
 * positive. The cross product must fit in Long (coordinates up to about 2e9 in absolute value).
 */
fun argCompare(x1: Long, y1: Long, x2: Long, y2: Long): Int {
    val half1 = if (y1 < 0) 0 else if (y1 > 0) 2 else if (x1 < 0) 3 else 1
    val half2 = if (y2 < 0) 0 else if (y2 > 0) 2 else if (x2 < 0) 3 else 1
    if (half1 != half2) {
        return half1 - half2
    }
    val cross = x1 * y2 - y1 * x2
    return if (cross > 0) -1 else if (cross < 0) 1 else 0
}

/**
 * Indices of the vectors `(x[i], y[i])` sorted by polar angle in `(-pi, pi]` (see [argCompare]); vectors of the
 * same direction go in increasing order of index. O(n log n).
 */
fun sortByArgument(x: LongArray, y: LongArray): IntArray {
    val order = IntArray(x.size) { it }
    return sort(order, IntComparator { a, b ->
        val result = argCompare(x[a], y[a], x[b], y[b])
        if (result != 0) result else a - b
    })
}
