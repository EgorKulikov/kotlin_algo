package net.egork.graph

open class BidirectionalGraph(vertexCount: Int, edgeCapacity: Int) : Graph(vertexCount, 2 * edgeCapacity) {
    var transposedEdge: IntArray = IntArray(2 * edgeCapacity)

    constructor(vertexCount: Int) : this(vertexCount, vertexCount)

    override fun addEdge(fromID: Int, toID: Int, weight: Long, capacity: Long, reverseEdge: Int): Int {
        val lastEdgeCount = edgeCount
        super.addEdge(fromID, toID, weight, capacity, reverseEdge)
        super.addEdge(toID, fromID, weight, capacity, if (reverseEdge == -1) -1 else reverseEdge + 1)
        this.transposedEdge[lastEdgeCount] = lastEdgeCount + 1
        this.transposedEdge[lastEdgeCount + 1] = lastEdgeCount
        return lastEdgeCount
    }

    override val entriesPerEdge: Int
        get() = 2

    final override fun transposed(id: Int): Int {
        return transposedEdge[id]
    }

    override fun ensureEdgeCapacity(size: Int) {
        if (size > edgeCapacity) {
            super.ensureEdgeCapacity(size)
            transposedEdge = resize(transposedEdge, edgeCapacity)
        }
    }

    companion object {
        fun createGraph(vertexCount: Int, from: IntArray, to: IntArray): BidirectionalGraph {
            val graph = BidirectionalGraph(vertexCount, from.size)
            for (i in from.indices) {
                graph.addSimpleEdge(from[i], to[i])
            }
            return graph
        }

        fun createWeightedGraph(vertexCount: Int, from: IntArray, to: IntArray, weight: LongArray): BidirectionalGraph {
            val graph = BidirectionalGraph(vertexCount, from.size)
            for (i in from.indices) {
                graph.addWeightedEdge(from[i], to[i], weight[i])
            }
            return graph
        }

        fun createFlowGraph(vertexCount: Int, from: IntArray, to: IntArray, capacity: LongArray): BidirectionalGraph {
            val graph = BidirectionalGraph(vertexCount, from.size * 2)
            for (i in from.indices) {
                graph.addFlowEdge(from[i], to[i], capacity[i])
            }
            return graph
        }

        fun createFlowWeightedGraph(
            vertexCount: Int, from: IntArray, to: IntArray, weight: LongArray, capacity: LongArray
        ): BidirectionalGraph {
            val graph = BidirectionalGraph(vertexCount, from.size * 2)
            for (i in from.indices) {
                graph.addFlowWeightedEdge(from[i], to[i], weight[i], capacity[i])
            }
            return graph
        }
    }
}
