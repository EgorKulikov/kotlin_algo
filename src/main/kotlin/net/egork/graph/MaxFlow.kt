package net.egork.graph

import net.egork.generated.collections.queue.IntArrayQueue
import net.egork.generated.collections.queue.IntQueue
import java.util.Arrays

class MaxFlow(private val graph: Graph, private val source: Int, private val destination: Int) {
    private val queue: IntQueue
    private val distance: IntArray
    private val nextEdge: IntArray

    init {
        val vertexCount = graph.vertexCount
        queue = IntArrayQueue(vertexCount)
        distance = IntArray(vertexCount)
        nextEdge = IntArray(vertexCount)
    }

    fun dinic(): Long {
        var totalFlow = 0L
        while (true) {
            edgeDistances()
            if (distance[destination] == -1) {
                break
            }
            Arrays.fill(nextEdge, -2)
            totalFlow += dinicImpl(source, Long.MAX_VALUE)
        }
        return totalFlow
    }

    private fun edgeDistances() {
        Arrays.fill(distance, -1)
        distance[source] = 0
        queue.add(source)
        while (!queue.isEmpty) {
            val current = queue.poll()
            var id = graph.firstOutbound(current)
            while (id != -1) {
                if (graph.capacity(id) != 0L) {
                    val next = graph.destination(id)
                    if (distance[next] == -1) {
                        distance[next] = distance[current] + 1
                        queue.add(next)
                    }
                }
                id = graph.nextOutbound(id)
            }
        }
    }

    private fun dinicImpl(source: Int, maxFlow: Long): Long {
        var flow = maxFlow
        if (source == destination) {
            return flow
        }
        if (flow == 0L || distance[source] == distance[destination]) {
            return 0
        }
        var id = nextEdge[source]
        if (id == -2) {
            id = graph.firstOutbound(source)
            nextEdge[source] = id
        }
        var totalPushed = 0L
        while (id != -1) {
            val nextDestinationID = graph.destination(id)
            if (graph.capacity(id) != 0L && distance[nextDestinationID] == distance[source] + 1) {
                val pushed = dinicImpl(nextDestinationID, minOf(flow, graph.capacity(id)))
                if (pushed != 0L) {
                    graph.pushFlow(id, pushed)
                    flow -= pushed
                    totalPushed += pushed
                    if (flow == 0L) {
                        return totalPushed
                    }
                }
            }
            id = graph.nextOutbound(id)
            nextEdge[source] = id
        }
        return totalPushed
    }

    companion object {
        fun dinic(graph: Graph, source: Int, destination: Int): Long {
            return MaxFlow(graph, source, destination).dinic()
        }
    }
}
