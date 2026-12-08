package net.egork.geometry

import net.egork.generated.collections.comparator.IntComparator
import net.egork.misc.sort
import java.util.TreeMap

/**
 * Candidate edges for the minimum spanning tree of the points `(x[i], y[i])` under the Manhattan metric: for
 * every point only the nearest point in each octant matters, which gives at most 4n edges containing an MST.
 * Returns a flat array: edge `e` joins points `result[2 * e]` and `result[2 * e + 1]`. O(n log n).
 * `|x| + |y|` must fit in Long.
 */
fun manhattanMstCandidates(x: LongArray, y: LongArray): IntArray {
    val n = x.size
    var px = x.copyOf()
    var py = y.copyOf()
    val ids = IntArray(n) { it }
    val result = IntArray(8 * n)
    var size = 0
    val sweep = TreeMap<Long, Int>()
    for (orientation in 0 until 4) {
        val cx = px
        val cy = py
        sort(ids, IntComparator { a, b ->
            val first = cx[a] + cy[a]
            val second = cx[b] + cy[b]
            if (first < second) -1 else if (first > second) 1 else 0
        })
        // the map (keyed by -y) holds points still waiting for their nearest neighbour in the octant
        sweep.clear()
        for (i in ids) {
            val iterator = sweep.tailMap(-cy[i], true).entries.iterator()
            while (iterator.hasNext()) {
                val j = iterator.next().value
                if (cx[i] - cx[j] < cy[i] - cy[j]) {
                    break
                }
                result[size++] = i
                result[size++] = j
                iterator.remove()
            }
            sweep[-cy[i]] = i
        }
        // next orientation: mirror across x = y, then negate x, alternately
        if (orientation % 2 == 0) {
            px = cy
            py = cx
        } else {
            for (i in 0 until n) {
                cx[i] = -cx[i]
            }
        }
    }
    return result.copyOf(size)
}

/**
 * Minimum spanning tree of the points `(x[i], y[i])` under the Manhattan metric in O(n log n).
 * Returns a flat array of n - 1 edges in non-decreasing order of length: edge `e` joins points `result[2 * e]`
 * and `result[2 * e + 1]`.
 */
fun manhattanMst(x: LongArray, y: LongArray): IntArray {
    val n = x.size
    val candidates = manhattanMstCandidates(x, y)
    val count = candidates.size / 2
    val weight = LongArray(count)
    for (e in 0 until count) {
        val a = candidates[2 * e]
        val b = candidates[2 * e + 1]
        weight[e] = Math.abs(x[a] - x[b]) + Math.abs(y[a] - y[b])
    }
    val order = sort(IntArray(count) { it }, IntComparator { a, b ->
        if (weight[a] < weight[b]) -1 else if (weight[a] > weight[b]) 1 else 0
    })
    val parent = IntArray(n) { it }
    val result = IntArray(2 * maxOf(n - 1, 0))
    var size = 0
    for (e in order) {
        var a = candidates[2 * e]
        var b = candidates[2 * e + 1]
        while (parent[a] != a) {
            parent[a] = parent[parent[a]]
            a = parent[a]
        }
        while (parent[b] != b) {
            parent[b] = parent[parent[b]]
            b = parent[b]
        }
        if (a != b) {
            parent[a] = b
            result[size++] = candidates[2 * e]
            result[size++] = candidates[2 * e + 1]
        }
    }
    return result
}
