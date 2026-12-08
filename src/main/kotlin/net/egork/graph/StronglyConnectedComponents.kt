package net.egork.graph

import net.egork.collections.ComparablePair
import java.util.Arrays

class StronglyConnectedComponents private constructor(private val graph: Graph) {
    private val vertexCount: Int = graph.vertexCount
    private val order: IntArray = IntArray(vertexCount)
    private val visited: BooleanArray = BooleanArray(vertexCount)
    private var index = 0
    private val condensed: IntArray = IntArray(vertexCount)
    private val next: IntArray = IntArray(vertexCount) { -1 }
    private var key = 0
    private val queue: IntArray = IntArray(vertexCount)
    private var queueSize = 0

    private fun kosaraju(): ComparablePair<IntArray, Graph> {
        for (i in 0 until vertexCount) {
            if (!visited[i]) {
                firstDFS(i)
            }
        }
        Arrays.fill(visited, false)
        val result = Graph(0)
        index = 0
        for (i in vertexCount - 1 downTo 0) {
            if (!visited[order[i]]) {
                key = i
                queueSize = 0
                secondDFS(order[i])
                result.addVertices(1)
                for (j in 0 until queueSize) {
                    result.addSimpleEdge(queue[j], index)
                }
                index++
            }
        }
        return ComparablePair.makePair(condensed, result)
    }

    private fun secondDFS(vertexID: Int) {
        if (visited[vertexID]) {
            if (condensed[vertexID] != index) {
                if (next[condensed[vertexID]] != key) {
                    next[condensed[vertexID]] = key
                    queue[queueSize++] = condensed[vertexID]
                }
            }
            return
        }
        condensed[vertexID] = index
        visited[vertexID] = true
        var edgeID = graph.firstInbound(vertexID)
        while (edgeID != -1) {
            secondDFS(graph.source(edgeID))
            edgeID = graph.nextInbound(edgeID)
        }
    }

    private fun firstDFS(vertexID: Int) {
        if (visited[vertexID]) {
            return
        }
        visited[vertexID] = true
        var edgeID = graph.firstOutbound(vertexID)
        while (edgeID != -1) {
            firstDFS(graph.destination(edgeID))
            edgeID = graph.nextOutbound(edgeID)
        }
        order[index++] = vertexID
    }

    companion object {
        fun kosaraju(graph: Graph): ComparablePair<IntArray, Graph> {
            return StronglyConnectedComponents(graph).kosaraju()
        }
    }
}
