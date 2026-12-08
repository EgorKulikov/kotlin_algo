package net.egork.graph

/**
 * Floyd-Warshall: shortest distances between all pairs of vertices of a directed graph whose weights may be
 * negative. O(n^3).
 *
 * `result[i][j]` is `Long.MAX_VALUE` if `j` is unreachable from `i` and `Long.MIN_VALUE` if the distance is
 * unbounded (some walk from `i` to `j` passes through a negative cycle).
 */
fun floydWarshall(graph: Graph): Array<LongArray> {
    val n = graph.vertexCount
    val result = Array(n) { LongArray(n) }
    var hasNegative = false
    for (i in 0 until n) {
        val row = result[i]
        row.fill(Long.MAX_VALUE)
        row[i] = 0
        var edge = graph.firstOutbound(i)
        while (edge != -1) {
            val to = graph.destination(edge)
            val weight = graph.weight(edge)
            if (weight < row[to]) {
                row[to] = weight
            }
            if (weight < 0) {
                hasNegative = true
            }
            edge = graph.nextOutbound(edge)
        }
    }
    for (k in 0 until n) {
        val through = result[k]
        for (i in 0 until n) {
            val row = result[i]
            val first = row[k]
            if (first == Long.MAX_VALUE) {
                continue
            }
            if (first == Long.MIN_VALUE) {
                for (j in 0 until n) {
                    if (through[j] != Long.MAX_VALUE) {
                        row[j] = Long.MIN_VALUE
                    }
                }
                continue
            }
            for (j in 0 until n) {
                val second = through[j]
                if (second == Long.MAX_VALUE) {
                    continue
                }
                if (second == Long.MIN_VALUE) {
                    row[j] = Long.MIN_VALUE
                } else if (first + second < row[j]) {
                    row[j] = first + second
                }
            }
        }
        if (hasNegative) {
            // mark what is already known to be unbounded right away, so that the values do not blow up
            for (c in 0 until n) {
                val diagonal = result[c][c]
                if (diagonal < 0 && diagonal != Long.MIN_VALUE) {
                    floydWarshallMarkUnbounded(result, c)
                }
            }
        }
    }
    if (hasNegative) {
        for (c in 0 until n) {
            if (result[c][c] == Long.MIN_VALUE) {
                floydWarshallMarkUnbounded(result, c)
            }
        }
    }
    return result
}

private fun floydWarshallMarkUnbounded(result: Array<LongArray>, center: Int) {
    val n = result.size
    val through = result[center]
    through[center] = Long.MIN_VALUE
    for (i in 0 until n) {
        val row = result[i]
        if (row[center] == Long.MAX_VALUE) {
            continue
        }
        for (j in 0 until n) {
            if (through[j] != Long.MAX_VALUE) {
                row[j] = Long.MIN_VALUE
            }
        }
    }
}
