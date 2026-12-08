package net.egork.graph

class DFSOrder {
    val position: IntArray
    val end: IntArray

    constructor(graph: Graph) : this(graph, 0)

    constructor(graph: Graph, root: Int) {
        val count = graph.vertexCount
        position = IntArray(count)
        end = IntArray(count)
        val edge = IntArray(count)
        val stack = IntArray(count)
        for (i in 0 until count) {
            edge[i] = graph.firstOutbound(i)
        }
        stack[0] = root
        var size = 1
        position[root] = 0
        var index = 0
        while (size > 0) {
            val current = stack[size - 1]
            if (edge[current] == -1) {
                end[current] = index
                size--
            } else {
                val next = graph.destination(edge[current])
                edge[current] = graph.nextOutbound(edge[current])
                position[next] = ++index
                stack[size++] = next
            }
        }
    }

    constructor(graph: BidirectionalGraph) : this(graph, 0)

    constructor(graph: BidirectionalGraph, root: Int) {
        val count = graph.vertexCount
        position = IntArray(count)
        end = IntArray(count)
        val edge = IntArray(count)
        val stack = IntArray(count)
        val last = IntArray(count)
        for (i in 0 until count) {
            edge[i] = graph.firstOutbound(i)
        }
        stack[0] = root
        last[root] = -1
        var size = 1
        position[root] = 0
        var index = 0
        while (size > 0) {
            val current = stack[size - 1]
            if (edge[current] == -1) {
                end[current] = index
                size--
            } else {
                val next = graph.destination(edge[current])
                if (next == last[current]) {
                    edge[current] = graph.nextOutbound(edge[current])
                    continue
                }
                edge[current] = graph.nextOutbound(edge[current])
                position[next] = ++index
                last[next] = current
                stack[size++] = next
            }
        }
    }
}
