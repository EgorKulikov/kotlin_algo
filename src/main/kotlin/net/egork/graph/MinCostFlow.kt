package net.egork.graph

import net.egork.collections.ComparablePair
import net.egork.collections.intcollection.Heap
import net.egork.generated.collections.comparator.IntComparator
import net.egork.numbers.longCompare
import java.util.Arrays

class MinCostFlow(
    private val graph: Graph,
    private val source: Int,
    private val destination: Int,
    hasNegativeEdges: Boolean
) {
    private val vertexCount: Int = graph.vertexCount
    private val phi: LongArray = LongArray(vertexCount)
    private val dijkstraResult: LongArray
    private val lastEdge: IntArray
    private val heap: Heap?
    private val visited: IntArray?
    private var visitIndex = 0

    init {
        if (hasNegativeEdges) {
            fordBellman()
        }
        val dijkstraResult = LongArray(vertexCount)
        this.dijkstraResult = dijkstraResult
        lastEdge = IntArray(vertexCount)
        if (graph.isSparse) {
            heap = Heap(vertexCount, IntComparator { first, second ->
                longCompare(dijkstraResult[first], dijkstraResult[second])
            }, vertexCount)
            visited = null
        } else {
            heap = null
            visited = IntArray(vertexCount)
        }
    }

    private fun fordBellman() {
        Arrays.fill(phi, Long.MAX_VALUE)
        phi[source] = 0
        val inQueue = BooleanArray(vertexCount)
        val queue = IntArray(vertexCount + 1)
        queue[0] = source
        inQueue[source] = true
        var stepCount = 0
        var head = 0
        var end = 1
        val maxSteps = 2 * vertexCount * vertexCount
        while (head != end) {
            val vertex = queue[head++]
            if (head == queue.size) {
                head = 0
            }
            inQueue[vertex] = false
            var edgeID = graph.firstOutbound(vertex)
            while (edgeID != -1) {
                val total = phi[vertex] + graph.weight(edgeID)
                val destination = graph.destination(edgeID)
                if (graph.capacity(edgeID) != 0L && phi[destination] > total) {
                    phi[destination] = total
                    if (!inQueue[destination]) {
                        queue[end++] = destination
                        inQueue[destination] = true
                        if (end == queue.size) {
                            end = 0
                        }
                    }
                }
                edgeID = graph.nextOutbound(edgeID)
            }
            if (++stepCount > maxSteps) {
                throw IllegalArgumentException("Graph contains negative cycle")
            }
        }
    }

    fun minCostMaxFlow(): ComparablePair<Long, Long> {
        return minCostMaxFlow(Long.MAX_VALUE)
    }

    fun minCostMaxFlow(maxFlow: Long): ComparablePair<Long, Long> {
        var remaining = maxFlow
        var cost = 0L
        var flow = 0L
        while (remaining != 0L) {
            if (graph.isSparse) {
                dijkstraAlgorithm()
            } else {
                dijkstraAlgorithmFull()
            }
            if (lastEdge[destination] == -1) {
                return ComparablePair.makePair(cost, flow)
            }
            for (i in dijkstraResult.indices) {
                if (dijkstraResult[i] != Long.MAX_VALUE) {
                    phi[i] += dijkstraResult[i]
                }
            }
            var vertex = destination
            var currentFlow = remaining
            var currentCost = 0L
            while (vertex != source) {
                val edgeID = lastEdge[vertex]
                currentFlow = minOf(currentFlow, graph.capacity(edgeID))
                currentCost += graph.weight(edgeID)
                vertex = graph.source(edgeID)
            }
            remaining -= currentFlow
            cost += currentCost * currentFlow
            flow += currentFlow
            vertex = destination
            while (vertex != source) {
                val edgeID = lastEdge[vertex]
                graph.pushFlow(edgeID, currentFlow)
                vertex = graph.source(edgeID)
            }
        }
        return ComparablePair.makePair(cost, flow)
    }

    private fun dijkstraAlgorithm() {
        val heap = this.heap!!
        Arrays.fill(dijkstraResult, Long.MAX_VALUE)
        Arrays.fill(lastEdge, -1)
        dijkstraResult[source] = 0
        heap.add(source)
        while (!heap.isEmpty) {
            val current = heap.poll()
            var edgeID = graph.firstOutbound(current)
            while (edgeID != -1) {
                if (graph.capacity(edgeID) != 0L) {
                    val next = graph.destination(edgeID)
                    val total = graph.weight(edgeID) - phi[next] + phi[current] + dijkstraResult[current]
                    if (dijkstraResult[next] > total) {
                        dijkstraResult[next] = total
                        if (heap.getIndex(next) == -1) {
                            heap.add(next)
                        } else {
                            heap.shiftUp(heap.getIndex(next))
                        }
                        lastEdge[next] = edgeID
                    }
                }
                edgeID = graph.nextOutbound(edgeID)
            }
        }
    }

    private fun dijkstraAlgorithmFull() {
        val visited = this.visited!!
        visitIndex++
        Arrays.fill(dijkstraResult, Long.MAX_VALUE)
        lastEdge[destination] = -1
        dijkstraResult[source] = 0
        for (i in 0 until vertexCount) {
            var index = -1
            var length = Long.MAX_VALUE
            for (j in 0 until vertexCount) {
                if (visited[j] != visitIndex && dijkstraResult[j] < length) {
                    length = dijkstraResult[j]
                    index = j
                }
            }
            if (index == -1) {
                return
            }
            visited[index] = visitIndex
            var edgeID = graph.firstOutbound(index)
            while (edgeID != -1) {
                if (graph.capacity(edgeID) != 0L) {
                    val next = graph.destination(edgeID)
                    if (visited[next] != visitIndex) {
                        val total = graph.weight(edgeID) - phi[next] + phi[index] + length
                        if (dijkstraResult[next] > total) {
                            dijkstraResult[next] = total
                            lastEdge[next] = edgeID
                        }
                    }
                }
                edgeID = graph.nextOutbound(edgeID)
            }
        }
    }

    companion object {
        fun minCostMaxFlow(
            graph: Graph, source: Int, destination: Int, hasNegativeEdges: Boolean
        ): ComparablePair<Long, Long> {
            return MinCostFlow(graph, source, destination, hasNegativeEdges).minCostMaxFlow()
        }

        fun minCostMaxFlow(
            graph: Graph, source: Int, destination: Int, hasNegativeEdges: Boolean, maxFlow: Long
        ): ComparablePair<Long, Long> {
            return MinCostFlow(graph, source, destination, hasNegativeEdges).minCostMaxFlow(maxFlow)
        }
    }
}
