package net.egork.graph

import net.egork.collections.ComparablePair

/**
 * Bellman-Ford: shortest distances from [source] in a directed graph whose weights may be negative. O(n * m).
 *
 * Returns (distance, last) like `dijkstraAlgorithm`: `distance[v]` is `Long.MAX_VALUE` if `v` is unreachable and
 * `Long.MIN_VALUE` if the distance is unbounded (a negative cycle is reachable from [source] and `v` is reachable
 * from it); `last[v]` is the id of the last edge of a shortest path, -1 for the source and unreachable vertices
 * (meaningless for vertices with unbounded distance).
 */
fun bellmanFord(graph: Graph, source: Int): ComparablePair<LongArray, IntArray> {
    val n = graph.vertexCount
    val m = graph.edgeCount
    val distance = LongArray(n)
    distance.fill(Long.MAX_VALUE)
    val last = IntArray(n)
    last.fill(-1)
    distance[source] = 0
    var updated = true
    var round = 0
    while (updated && round < n) {
        updated = false
        for (edge in 0 until m) {
            val from = graph.source(edge)
            if (distance[from] == Long.MAX_VALUE || graph.isRemoved(edge)) {
                continue
            }
            val to = graph.destination(edge)
            val candidate = distance[from] + graph.weight(edge)
            if (candidate < distance[to]) {
                distance[to] = candidate
                last[to] = edge
                updated = true
            }
        }
        round++
    }
    if (!updated) {
        return ComparablePair.makePair(distance, last)
    }
    val stack = IntArray(n)
    var size = 0
    for (edge in 0 until m) {
        val from = graph.source(edge)
        if (distance[from] == Long.MAX_VALUE || graph.isRemoved(edge)) {
            continue
        }
        val to = graph.destination(edge)
        if (distance[to] != Long.MIN_VALUE &&
            (distance[from] == Long.MIN_VALUE || distance[from] + graph.weight(edge) < distance[to])
        ) {
            distance[to] = Long.MIN_VALUE
            stack[size++] = to
        }
    }
    while (size > 0) {
        val current = stack[--size]
        var edge = graph.firstOutbound(current)
        while (edge != -1) {
            val to = graph.destination(edge)
            if (distance[to] != Long.MIN_VALUE) {
                distance[to] = Long.MIN_VALUE
                stack[size++] = to
            }
            edge = graph.nextOutbound(edge)
        }
    }
    return ComparablePair.makePair(distance, last)
}
