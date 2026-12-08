package net.egork.graph

/**
 * Breadth-first search: the number of edges on the shortest path from [source] to every vertex, -1 for
 * unreachable vertices. O(n + m).
 */
fun edgeDistances(graph: Graph, source: Int): IntArray {
    val n = graph.vertexCount
    val distance = IntArray(n)
    distance.fill(-1)
    val queue = IntArray(n)
    distance[source] = 0
    queue[0] = source
    var tail = 1
    var head = 0
    while (head < tail) {
        val current = queue[head++]
        var edge = graph.firstOutbound(current)
        while (edge != -1) {
            val next = graph.destination(edge)
            if (distance[next] == -1) {
                distance[next] = distance[current] + 1
                queue[tail++] = next
            }
            edge = graph.nextOutbound(edge)
        }
    }
    return distance
}

/**
 * 0-1 BFS: shortest distances from [source] in a graph whose edge weights are 0 or 1 (an edge with a non-zero
 * weight counts as 1), -1 for unreachable vertices. O(n + m).
 */
fun zeroOneDistances(graph: Graph, source: Int): IntArray {
    val n = graph.vertexCount
    val distance = IntArray(n)
    distance.fill(-1)
    val done = BooleanArray(n)
    var current = IntArray(n)
    var next = IntArray(n)
    var currentSize = 1
    current[0] = source
    distance[source] = 0
    while (currentSize > 0) {
        var nextSize = 0
        while (currentSize > 0) {
            val vertex = current[--currentSize]
            if (done[vertex]) {
                continue
            }
            done[vertex] = true
            var edge = graph.firstOutbound(vertex)
            while (edge != -1) {
                val to = graph.destination(edge)
                if (graph.weight(edge) == 0L) {
                    if (distance[to] == -1 || distance[to] > distance[vertex]) {
                        distance[to] = distance[vertex]
                        current[currentSize++] = to
                    }
                } else if (distance[to] == -1) {
                    distance[to] = distance[vertex] + 1
                    next[nextSize++] = to
                }
                edge = graph.nextOutbound(edge)
            }
        }
        val swap = current
        current = next
        next = swap
        currentSize = nextSize
    }
    return distance
}

/** Number of edges on the longest path of a tree (given with edges in both directions). O(n). */
fun treeDiameter(graph: Graph): Int {
    val n = graph.vertexCount
    if (n == 0) {
        return 0
    }
    val fromFirst = edgeDistances(graph, 0)
    var end = 0
    for (i in 1 until n) {
        if (fromFirst[i] > fromFirst[end]) {
            end = i
        }
    }
    val fromEnd = edgeDistances(graph, end)
    var result = 0
    for (i in 0 until n) {
        result = maxOf(result, fromEnd[i])
    }
    return result
}

/**
 * Centers of a tree (given with edges in both directions): the one or two middle vertices of its longest path,
 * i.e. the vertices with the smallest distance to the farthest vertex, in increasing order. O(n).
 */
fun treeCenters(graph: Graph): IntArray {
    val n = graph.vertexCount
    if (n == 0) {
        return IntArray(0)
    }
    val fromRoot = edgeDistances(graph, 0)
    var first = 0
    for (i in 1 until n) {
        if (fromRoot[i] > fromRoot[first]) {
            first = i
        }
    }
    val fromFirst = edgeDistances(graph, first)
    var second = 0
    for (i in 1 until n) {
        if (fromFirst[i] > fromFirst[second]) {
            second = i
        }
    }
    val fromSecond = edgeDistances(graph, second)
    val small = fromFirst[second] / 2
    val large = (fromFirst[second] + 1) / 2
    val result = IntArray(2)
    var count = 0
    for (i in 0 until n) {
        if (fromFirst[i] == small && fromSecond[i] == large || fromFirst[i] == large && fromSecond[i] == small) {
            result[count++] = i
        }
    }
    return result.copyOf(count)
}
