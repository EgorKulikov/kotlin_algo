package net.egork.collections

import net.egork.generated.collections.list.LongArrayWrapper

/**
 * Li Chao tree: minimum of a set of lines `a * x + b` (or of lines restricted to a range of `x`) at a fixed
 * set of query coordinates. Adding a line is O(log n), a segment O(log^2 n), a query O(log n).
 * For maximum insert `(-a, -b)` and negate the answer. `a * x + b` must fit in `Long`.
 */
class LiChaoTree {
    // sorted distinct query coordinates, padded to a power of two with the last value
    private val xs: LongArray
    private val n: Int
    private val size: Int
    private val has: BooleanArray
    private val la: LongArray
    private val lb: LongArray

    /** Tree over the given query coordinates (any order, duplicates allowed, at least one). */
    constructor(points: LongArray) {
        val sorted = points.copyOf()
        LongArrayWrapper(sorted).sort()
        var count = 0
        for (i in sorted.indices) {
            if (i == 0 || sorted[i] != sorted[i - 1]) {
                sorted[count++] = sorted[i]
            }
        }
        n = count
        size = if (n <= 1) 1 else Integer.highestOneBit(n - 1) shl 1
        xs = LongArray(size)
        System.arraycopy(sorted, 0, xs, 0, n)
        for (i in n until size) {
            xs[i] = xs[n - 1]
        }
        has = BooleanArray(2 * size)
        la = LongArray(2 * size)
        lb = LongArray(2 * size)
    }

    /** Tree over every integer of `[lo, hi)`; meant for small ranges. */
    constructor(lo: Long, hi: Long) : this(LongArray((hi - lo).toInt()) { lo + it })

    // inserts the line into node k that covers coordinate indices [l, r)
    private fun addAt(node: Int, left: Int, right: Int, lineA: Long, lineB: Long) {
        var k = node
        var l = left
        var r = right
        var a = lineA
        var b = lineB
        while (true) {
            if (!has[k]) {
                has[k] = true
                la[k] = a
                lb[k] = b
                return
            }
            val m = (l + r) ushr 1
            val leftBetter = a * xs[l] + b < la[k] * xs[l] + lb[k]
            val midBetter = a * xs[m] + b < la[k] * xs[m] + lb[k]
            if (midBetter) {
                val ta = la[k]
                val tb = lb[k]
                la[k] = a
                lb[k] = b
                a = ta
                b = tb
            }
            if (r - l == 1) {
                return
            }
            if (leftBetter != midBetter) {
                k = 2 * k
                r = m
            } else {
                k = 2 * k + 1
                l = m
            }
        }
    }

    // number of coordinates that are < x
    private fun lowerBound(x: Long): Int {
        var lo = 0
        var hi = n
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (xs[mid] < x) {
                lo = mid + 1
            } else {
                hi = mid
            }
        }
        return lo
    }

    fun addLine(a: Long, b: Long) {
        addAt(1, 0, size, a, b)
    }

    /** Adds `a * x + b` only for coordinates `x` in `[from, to)`. */
    fun addSegment(from: Long, to: Long, a: Long, b: Long) {
        var l = lowerBound(from) + size
        var r = lowerBound(to) + size
        while (l < r) {
            if (l and 1 == 1) {
                addToNode(l++, a, b)
            }
            if (r and 1 == 1) {
                addToNode(--r, a, b)
            }
            l = l shr 1
            r = r shr 1
        }
    }

    private fun addToNode(k: Int, a: Long, b: Long) {
        val level = 31 - Integer.numberOfLeadingZeros(k)
        val width = size ushr level
        val start = (k - (1 shl level)) * width
        addAt(k, start, start + width, a, b)
    }

    /**
     * Minimum over the inserted lines at [x], which must be one of the tree's coordinates;
     * `Long.MAX_VALUE` if no line covers it.
     */
    fun min(x: Long): Long {
        var k = lowerBound(x) + size
        var best = Long.MAX_VALUE
        while (k >= 1) {
            if (has[k]) {
                val v = la[k] * x + lb[k]
                if (v < best) {
                    best = v
                }
            }
            k = k shr 1
        }
        return best
    }
}
