package net.egork.graph

private fun eulerPathSearch(graph: Graph, bidirectional: BidirectionalGraph?): IntArray? {
    val n = graph.vertexCount
    val total = graph.edgeCount
    val balance = IntArray(n)
    var live = 0
    for (edge in 0 until total) {
        if (!graph.isRemoved(edge)) {
            live++
            balance[graph.source(edge)]++
            if (bidirectional == null) {
                balance[graph.destination(edge)]--
            }
        }
    }
    var start = -1
    if (bidirectional != null) {
        live = live shr 1
        var odd = 0
        for (i in 0 until n) {
            if ((balance[i] and 1) == 1) {
                odd++
                start = i
            }
        }
        if (odd > 2) {
            return null
        }
    } else {
        var negative = 0
        for (i in 0 until n) {
            if (balance[i] == 1 && start == -1) {
                start = i
            } else if (balance[i] == -1 && negative == 0) {
                negative++
            } else if (balance[i] != 0) {
                return null
            }
        }
    }
    if (live == 0) {
        return IntArray(0)
    }
    if (start == -1) {
        for (edge in 0 until total) {
            if (!graph.isRemoved(edge)) {
                start = graph.source(edge)
                break
            }
        }
    }
    val used = BooleanArray(total)
    val cursor = IntArray(n)
    for (i in 0 until n) {
        cursor[i] = graph.firstOutbound(i)
    }
    val stack = IntArray(live + 1)
    val enterEdge = IntArray(live + 1)
    val result = IntArray(live)
    var count = live
    stack[0] = start
    enterEdge[0] = -1
    var size = 1
    while (size > 0) {
        val vertex = stack[size - 1]
        var edge = cursor[vertex]
        while (edge != -1 && used[edge]) {
            edge = graph.nextOutbound(edge)
        }
        if (edge == -1) {
            cursor[vertex] = -1
            size--
            if (size > 0) {
                result[--count] = enterEdge[size]
            }
        } else {
            cursor[vertex] = graph.nextOutbound(edge)
            used[edge] = true
            if (bidirectional != null) {
                used[bidirectional.transposed(edge)] = true
            }
            stack[size] = graph.destination(edge)
            enterEdge[size++] = edge
        }
    }
    return if (count == 0) result else null
}

private fun eulerPathVertices(graph: Graph, edges: IntArray?): IntArray? {
    if (edges == null) {
        return null
    }
    if (edges.isEmpty()) {
        return if (graph.vertexCount == 0) IntArray(0) else IntArray(1)
    }
    val result = IntArray(edges.size + 1)
    result[0] = graph.source(edges[0])
    for (i in edges.indices) {
        result[i + 1] = graph.destination(edges[i])
    }
    return result
}

/**
 * Euler path (or cycle, when all degrees are even) of an undirected graph: ids of the directed halves of all the
 * edges in the order and direction of traversal (`destination(result[i]) == source(result[i + 1])`), every
 * undirected edge exactly once; null if there is no such path. Vertices without edges are ignored; an empty array
 * is returned for a graph without edges. Iterative, O(n + m).
 */
fun eulerPathEdges(graph: BidirectionalGraph): IntArray? {
    return eulerPathSearch(graph, graph)
}

/**
 * Euler path (or cycle) of an undirected graph as the sequence of `m + 1` visited vertices, null if there is none.
 * For a graph without edges the path is the single vertex 0 (empty for an empty graph). Iterative, O(n + m).
 */
fun eulerPath(graph: BidirectionalGraph): IntArray? {
    return eulerPathVertices(graph, eulerPathSearch(graph, graph))
}

/**
 * Euler path (or cycle) of a directed graph: ids of all the edges in the order of traversal, null if there is no
 * such path. Vertices without edges are ignored; an empty array is returned for a graph without edges.
 * Do not pass a [BidirectionalGraph] here (it would be treated as a directed graph with twice as many edges).
 * Iterative, O(n + m).
 */
fun directedEulerPathEdges(graph: Graph): IntArray? {
    return eulerPathSearch(graph, null)
}

/**
 * Euler path (or cycle) of a directed graph as the sequence of `m + 1` visited vertices, null if there is none.
 * For a graph without edges the path is the single vertex 0 (empty for an empty graph). Iterative, O(n + m).
 */
fun directedEulerPath(graph: Graph): IntArray? {
    return eulerPathVertices(graph, eulerPathSearch(graph, null))
}
