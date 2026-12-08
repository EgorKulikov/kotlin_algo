package net.egork.collections

import net.egork.generated.collections.function.LongFilter
import net.egork.generated.collections.function.LongLongToLongFunction

/**
 * Iterative (bottom-up) segment tree over `Long` values with an arbitrary associative [combine]
 * (need not be commutative) and its [neutral] element. Positions are 0-based, ranges are half-open `[from, to)`.
 * Point update and range query in O(log n), no recursion.
 *
 * `SegmentTree(n, 0L) { a, b -> a + b }`, `SegmentTree(values, Long.MAX_VALUE) { a, b -> minOf(a, b) }`.
 */
class SegmentTree(private val n: Int, private val neutral: Long, private val combine: LongLongToLongFunction) {
    private val size = if (n <= 1) 1 else Integer.highestOneBit(n - 1) shl 1
    private val d = LongArray(2 * size)

    init {
        if (neutral != 0L) {
            d.fill(neutral)
        }
    }

    constructor(values: LongArray, neutral: Long, combine: LongLongToLongFunction) : this(values.size, neutral, combine) {
        System.arraycopy(values, 0, d, size, n)
        for (i in size - 1 downTo 1) {
            d[i] = combine.value(d[2 * i], d[2 * i + 1])
        }
    }

    val length: Int get() = n

    fun get(at: Int): Long = d[at + size]

    fun set(at: Int, value: Long) {
        var i = at + size
        d[i] = value
        i = i shr 1
        while (i >= 1) {
            d[i] = combine.value(d[2 * i], d[2 * i + 1])
            i = i shr 1
        }
    }

    /** `a[at] = combine(a[at], value)`. */
    fun update(at: Int, value: Long) = set(at, combine.value(d[at + size], value))

    /** Combination of `a[from], ..., a[to - 1]` in order; [neutral] for an empty range. */
    fun query(from: Int, to: Int): Long {
        var l = from + size
        var r = to + size
        var left = neutral
        var right = neutral
        while (l < r) {
            if (l and 1 == 1) {
                left = combine.value(left, d[l++])
            }
            if (r and 1 == 1) {
                right = combine.value(d[--r], right)
            }
            l = l shr 1
            r = r shr 1
        }
        return combine.value(left, right)
    }

    fun queryAll(): Long = d[1]

    /**
     * Largest `r` in `[from, n]` such that `pred(query(from, r))` holds, assuming `pred` is monotone
     * (true for the empty range, never true again after becoming false). Equivalently: `r` is the first
     * position where the running combination starting at [from] stops satisfying `pred`, or `n`. O(log n).
     */
    fun maxRight(from: Int, pred: LongFilter): Int {
        if (from >= n) {
            return n
        }
        var l = from + size
        var sm = neutral
        do {
            while (l and 1 == 0) {
                l = l shr 1
            }
            if (!pred.accept(combine.value(sm, d[l]))) {
                while (l < size) {
                    l = l shl 1
                    val cand = combine.value(sm, d[l])
                    if (pred.accept(cand)) {
                        sm = cand
                        l++
                    }
                }
                return minOf(l - size, n)
            }
            sm = combine.value(sm, d[l])
            l++
        } while (l and -l != l)
        return n
    }

    /**
     * Smallest `l` in `[0, to]` such that `pred(query(l, to))` holds, for monotone `pred` (true for the
     * empty range). `l - 1` is the last position where extending the range leftwards breaks `pred`. O(log n).
     */
    fun minLeft(to: Int, pred: LongFilter): Int {
        if (to <= 0) {
            return 0
        }
        var r = to + size
        var sm = neutral
        do {
            r--
            while (r > 1 && r and 1 == 1) {
                r = r shr 1
            }
            if (!pred.accept(combine.value(d[r], sm))) {
                while (r < size) {
                    r = 2 * r + 1
                    val cand = combine.value(d[r], sm)
                    if (pred.accept(cand)) {
                        sm = cand
                        r--
                    }
                }
                return r + 1 - size
            }
            sm = combine.value(d[r], sm)
        } while (r and -r != r)
        return 0
    }
}
