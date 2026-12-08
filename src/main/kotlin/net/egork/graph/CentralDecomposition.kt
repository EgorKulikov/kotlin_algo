package net.egork.graph

class CentralDecomposition private constructor(private val graph: Graph, private val callback: Callback) {
    fun interface Callback {
        fun call(center: Int, processed: BooleanArray, parent: Int, queue: IntArray, size: Int)
    }

    private val distance: IntArray
    private val last: IntArray
    private val mark: IntArray
    private val processed: BooleanArray
    private var current = 0
    private val queue: IntArray
    private var size = 0

    init {
        val n = graph.vertexCount
        distance = IntArray(n)
        last = IntArray(n)
        mark = IntArray(n)
        processed = BooleanArray(n)
        queue = IntArray(n)
    }

    private fun run(start: Int, parent: Int) {
        var vertex = calcDistances(start)
        vertex = calcDistances(vertex)
        val back = distance[vertex] shr 1
        for (i in 0 until back) {
            vertex = last[vertex]
        }
        callback.call(vertex, processed, parent, queue, size)
        processed[vertex] = true
        var i = graph.firstOutbound(vertex)
        while (i != -1) {
            val next = graph.destination(i)
            if (!processed[next]) {
                run(next, vertex)
            }
            i = graph.nextOutbound(i)
        }
    }

    private fun calcDistances(vertex: Int): Int {
        size = 1
        queue[0] = vertex
        current++
        mark[vertex] = current
        distance[vertex] = 0
        var i = 0
        while (i < size) {
            val current = queue[i]
            val cDist = distance[current]
            var j = graph.firstOutbound(current)
            while (j != -1) {
                val next = graph.destination(j)
                if (!processed[next] && mark[next] != this.current) {
                    mark[next] = this.current
                    distance[next] = cDist + 1
                    last[next] = current
                    queue[size++] = next
                }
                j = graph.nextOutbound(j)
            }
            i++
        }
        return queue[size - 1]
    }

    companion object {
        fun decompose(graph: Graph, callback: Callback) {
            CentralDecomposition(graph, callback).run(0, -1)
        }
    }
}
