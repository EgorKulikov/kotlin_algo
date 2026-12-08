package net.egork.geometry

import net.egork.generated.collections.comparator.IntComparator
import net.egork.misc.sort

/**
 * Indices `[i, j]` (i != j) of two of the integer points `(x[k], y[k])` at minimum Euclidean distance; needs at
 * least 2 points. Divide and conquer on exact squared distances, O(n log n). Coordinates up to 1e9 in absolute
 * value (the squared distance must fit in Long).
 */
fun closestPair(x: LongArray, y: LongArray): IntArray {
    val n = x.size
    val ids = sort(IntArray(n) { it }, IntComparator { a, b ->
        if (x[a] != x[b]) x[a].compareTo(x[b]) else y[a].compareTo(y[b])
    })
    val buffer = IntArray(n)
    val strip = IntArray(n)
    var bestFirst = ids[0]
    var bestSecond = ids[1]
    var bestDistance = (x[bestFirst] - x[bestSecond]) * (x[bestFirst] - x[bestSecond]) +
        (y[bestFirst] - y[bestSecond]) * (y[bestFirst] - y[bestSecond])

    // sorts ids[from, to) by y while updating the best pair
    fun solve(from: Int, to: Int) {
        if (to - from <= 3) {
            for (i in from until to) {
                for (j in i + 1 until to) {
                    val dx = x[ids[i]] - x[ids[j]]
                    val dy = y[ids[i]] - y[ids[j]]
                    val d = dx * dx + dy * dy
                    if (d < bestDistance) {
                        bestDistance = d
                        bestFirst = ids[i]
                        bestSecond = ids[j]
                    }
                }
            }
            for (i in from + 1 until to) {
                val id = ids[i]
                var j = i
                while (j > from && y[ids[j - 1]] > y[id]) {
                    ids[j] = ids[j - 1]
                    j--
                }
                ids[j] = id
            }
            return
        }
        val mid = (from + to) ushr 1
        val midX = x[ids[mid]]
        solve(from, mid)
        solve(mid, to)
        var i = from
        var j = mid
        for (k in from until to) {
            if (j == to || (i < mid && y[ids[i]] <= y[ids[j]])) {
                buffer[k] = ids[i++]
            } else {
                buffer[k] = ids[j++]
            }
        }
        System.arraycopy(buffer, from, ids, from, to - from)
        var size = 0
        for (k in from until to) {
            val id = ids[k]
            val dx = x[id] - midX
            if (dx * dx >= bestDistance) {
                continue
            }
            var p = size - 1
            while (p >= 0) {
                val other = strip[p]
                val dy = y[id] - y[other]
                if (dy * dy >= bestDistance) {
                    break
                }
                val ox = x[id] - x[other]
                val d = ox * ox + dy * dy
                if (d < bestDistance) {
                    bestDistance = d
                    bestFirst = other
                    bestSecond = id
                }
                p--
            }
            strip[size++] = id
        }
    }

    solve(0, n)
    return intArrayOf(bestFirst, bestSecond)
}

/**
 * Indices `[i, j]` of two of the integer points `(x[k], y[k])` at maximum Euclidean distance (for a single point
 * `[0, 0]`; the distance is 0 only when all points coincide); needs at least 1 point. Convex hull plus rotating calipers, exact, O(n log n).
 * Coordinates up to 1e9 in absolute value.
 */
fun farthestPair(x: LongArray, y: LongArray): IntArray {
    val n = x.size
    val ids = sort(IntArray(n) { it }, IntComparator { a, b ->
        if (x[a] != x[b]) x[a].compareTo(x[b]) else y[a].compareTo(y[b])
    })
    // strictly convex hull, counterclockwise
    val hull = IntArray(n + 1)
    var h = 0
    for (pass in 0 until 2) {
        val lower = h
        for (t in 0 until n) {
            val id = if (pass == 0) ids[t] else ids[n - 1 - t]
            while (h >= lower + 2) {
                val a = hull[h - 2]
                val b = hull[h - 1]
                if ((x[b] - x[a]) * (y[id] - y[a]) - (y[b] - y[a]) * (x[id] - x[a]) > 0) {
                    break
                }
                h--
            }
            hull[h++] = id
        }
        h--
    }
    if (h <= 1) {
        // all points coincide or n == 1 (then h == 0)
        return intArrayOf(ids[0], ids[0])
    }
    if (h == 2) {
        return intArrayOf(hull[0], hull[1])
    }
    var bestFirst = hull[0]
    var bestSecond = hull[1]
    var bestDistance = (x[bestFirst] - x[bestSecond]) * (x[bestFirst] - x[bestSecond]) +
        (y[bestFirst] - y[bestSecond]) * (y[bestFirst] - y[bestSecond])
    var j = 1
    for (i in 0 until h) {
        val a = hull[i]
        val b = hull[if (i + 1 == h) 0 else i + 1]
        val ex = x[b] - x[a]
        val ey = y[b] - y[a]
        // advance the antipodal vertex while the triangle area keeps growing
        while (true) {
            val nj = if (j + 1 == h) 0 else j + 1
            val current = ex * (y[hull[j]] - y[a]) - ey * (x[hull[j]] - x[a])
            val following = ex * (y[hull[nj]] - y[a]) - ey * (x[hull[nj]] - x[a])
            if (following > current) {
                j = nj
            } else {
                break
            }
        }
        val c = hull[j]
        var d = (x[a] - x[c]) * (x[a] - x[c]) + (y[a] - y[c]) * (y[a] - y[c])
        if (d > bestDistance) {
            bestDistance = d
            bestFirst = a
            bestSecond = c
        }
        d = (x[b] - x[c]) * (x[b] - x[c]) + (y[b] - y[c]) * (y[b] - y[c])
        if (d > bestDistance) {
            bestDistance = d
            bestFirst = b
            bestSecond = c
        }
    }
    return intArrayOf(bestFirst, bestSecond)
}
