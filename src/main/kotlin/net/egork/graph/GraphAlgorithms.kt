package net.egork.graph

fun topologicalSort(graph: Graph): IntArray? {
    val count = graph.vertexCount
    val order = IntArray(count)
    val degree = IntArray(count)
    var size = 0
    for (i in 0 until graph.edgeCount) {
        if (!graph.isRemoved(i)) {
            degree[graph.destination(i)]++
        }
    }
    for (i in 0 until count) {
        if (degree[i] == 0) {
            order[size++] = i
        }
    }
    var i = 0
    while (i < size) {
        val current = order[i]
        var j = graph.firstOutbound(current)
        while (j != -1) {
            val next = graph.destination(j)
            if (--degree[next] == 0) {
                order[size++] = next
            }
            j = graph.nextOutbound(j)
        }
        i++
    }
    if (size != count) {
        return null
    }
    return order
}
