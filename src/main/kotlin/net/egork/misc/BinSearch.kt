package net.egork.misc

import net.egork.generated.collections.function.DoubleFilter
import net.egork.generated.collections.function.IntFilter
import net.egork.generated.collections.function.LongFilter

/**
 * Smallest `v` in `[left, right]` with `predicate(v)` true, for a monotone predicate (false...false true...true);
 * `predicate(right)` is assumed true and is never evaluated, so [right] is returned when nothing below it fits.
 * O(log(right - left)) calls, no overflow for any `left <= right`.
 */
fun firstTrue(left: Int, right: Int, predicate: IntFilter): Int {
    var from = left
    var to = right
    while (from < to) {
        val middle = ((from.toLong() + to) shr 1).toInt()
        if (predicate.accept(middle)) {
            to = middle
        } else {
            from = middle + 1
        }
    }
    return from
}

/** See [firstTrue] for Int. */
fun firstTrue(left: Long, right: Long, predicate: LongFilter): Long {
    var from = left
    var to = right
    while (from < to) {
        val middle = from + ((to - from) ushr 1)
        if (predicate.accept(middle)) {
            to = middle
        } else {
            from = middle + 1
        }
    }
    return from
}

/**
 * Largest `v` in `[left, right]` with `predicate(v)` false, for a monotone predicate (false...false true...true);
 * `predicate(left)` is assumed false and is never evaluated, so [left] is returned when nothing above it fits.
 * O(log(right - left)) calls, no overflow for any `left <= right`.
 */
fun lastFalse(left: Int, right: Int, predicate: IntFilter): Int {
    var from = left
    var to = right
    while (from < to) {
        val middle = ((from.toLong() + to + 1) shr 1).toInt()
        if (predicate.accept(middle)) {
            to = middle - 1
        } else {
            from = middle
        }
    }
    return from
}

/** See [lastFalse] for Int. */
fun lastFalse(left: Long, right: Long, predicate: LongFilter): Long {
    var from = left
    var to = right
    while (from < to) {
        val difference = to - from
        val middle = from + (difference ushr 1) + (difference and 1)
        if (predicate.accept(middle)) {
            to = middle - 1
        } else {
            from = middle
        }
    }
    return from
}

/**
 * Boundary of a monotone predicate (false below, true above) on the real segment `[left, right]`, found by 100
 * bisections: [right] if the predicate is false everywhere, [left] if true everywhere.
 */
fun binSearchDouble(left: Double, right: Double, predicate: DoubleFilter): Double {
    var from = left
    var to = right
    for (i in 0 until 100) {
        val middle = (from + to) / 2
        if (predicate.accept(middle)) {
            to = middle
        } else {
            from = middle
        }
    }
    return (from + to) / 2
}
