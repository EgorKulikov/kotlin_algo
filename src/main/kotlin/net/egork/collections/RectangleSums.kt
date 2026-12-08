package net.egork.collections

import net.egork.misc.order

/**
 * Offline rectangle sums: point `i` is `(xs[i], ys[i])` with weight `ws[i]`; the answer to query `j` is the
 * total weight of points with `x1[j] <= x < x2[j]` and `y1[j] <= y < y2[j]`.
 * One sweep over x with a Fenwick tree over compressed y, O((n + q) log n).
 * (For a dense grid use `partialSums(Array<LongArray>)` instead.)
 */
fun rectangleSums(
    xs: LongArray, ys: LongArray, ws: LongArray, x1: LongArray, y1: LongArray, x2: LongArray, y2: LongArray
): LongArray {
    val n = xs.size
    val q = x1.size
    val yOrder = order(ys)
    val sortedYs = LongArray(n)
    var yCount = 0
    for (i in yOrder) {
        if (yCount == 0 || sortedYs[yCount - 1] != ys[i]) {
            sortedYs[yCount++] = ys[i]
        }
    }
    val rank = IntArray(n)
    for (i in 0 until n) {
        rank[i] = rectangleSumsLowerBound(sortedYs, yCount, ys[i])
    }
    val pointOrder = order(xs)
    // event 2 * j is the lower x edge of query j, event 2 * j + 1 the upper one
    val eventX = LongArray(2 * q)
    for (j in 0 until q) {
        eventX[2 * j] = x1[j]
        eventX[2 * j + 1] = x2[j]
    }
    val eventOrder = order(eventX)
    val tree = FenwickTree(yCount)
    val res = LongArray(q)
    var at = 0
    for (e in eventOrder) {
        val j = e shr 1
        if (x1[j] >= x2[j] || y1[j] >= y2[j]) {
            continue
        }
        val x = eventX[e]
        while (at < n && xs[pointOrder[at]] < x) {
            val p = pointOrder[at++]
            tree.add(rank[p], ws[p])
        }
        val sum = tree.get(
            rectangleSumsLowerBound(sortedYs, yCount, y1[j]), rectangleSumsLowerBound(sortedYs, yCount, y2[j]) - 1
        )
        if (e and 1 == 1) {
            res[j] += sum
        } else {
            res[j] -= sum
        }
    }
    return res
}

// number of the first `count` elements of `sorted` that are < value
private fun rectangleSumsLowerBound(sorted: LongArray, count: Int, value: Long): Int {
    var lo = 0
    var hi = count
    while (lo < hi) {
        val mid = (lo + hi) ushr 1
        if (sorted[mid] < value) {
            lo = mid + 1
        } else {
            hi = mid
        }
    }
    return lo
}
