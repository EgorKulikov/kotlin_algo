package net.egork.graph

/**
 * Dominator tree of a directed graph: for every vertex reachable from [root] its immediate dominator (the closest
 * vertex that lies on every path from [root] to it); -1 for the root itself and for unreachable vertices.
 * Lengauer-Tarjan with path compression, iterative, O(m log n).
 */
fun dominatorTree(graph: Graph, root: Int): IntArray {
    val n = graph.vertexCount
    // DFS numbering; everything below is indexed by DFS number
    val number = IntArray(n)
    number.fill(-1)
    val vertex = IntArray(n)
    val parent = IntArray(n)
    val stack = IntArray(n)
    val cursor = IntArray(n)
    number[root] = 0
    vertex[0] = root
    var count = 1
    stack[0] = root
    cursor[root] = graph.firstOutbound(root)
    var size = 1
    while (size > 0) {
        val current = stack[size - 1]
        val edge = cursor[current]
        if (edge == -1) {
            size--
            continue
        }
        cursor[current] = graph.nextOutbound(edge)
        val to = graph.destination(edge)
        if (number[to] == -1) {
            number[to] = count
            vertex[count] = to
            parent[count++] = number[current]
            cursor[to] = graph.firstOutbound(to)
            stack[size++] = to
        }
    }
    // predecessors among reachable vertices, as DFS numbers
    val start = IntArray(count + 1)
    for (i in 0 until count) {
        var edge = graph.firstOutbound(vertex[i])
        while (edge != -1) {
            start[number[graph.destination(edge)] + 1]++
            edge = graph.nextOutbound(edge)
        }
    }
    for (i in 0 until count) {
        start[i + 1] += start[i]
    }
    val fill = start.copyOf(count)
    val predecessors = IntArray(start[count])
    for (i in 0 until count) {
        var edge = graph.firstOutbound(vertex[i])
        while (edge != -1) {
            predecessors[fill[number[graph.destination(edge)]]++] = i
            edge = graph.nextOutbound(edge)
        }
    }
    val semi = IntArray(count)
    val label = IntArray(count)
    val dominator = IntArray(count)
    val ancestor = IntArray(count)
    val bucketHead = IntArray(count)
    val bucketNext = IntArray(count)
    for (i in 0 until count) {
        semi[i] = i
        label[i] = i
        ancestor[i] = -1
        bucketHead[i] = -1
        bucketNext[i] = -1
    }
    val path = stack
    for (w in count - 1 downTo 1) {
        for (i in start[w] until start[w + 1]) {
            val u = dominatorTreeEval(predecessors[i], ancestor, label, semi, path)
            if (semi[u] < semi[w]) {
                semi[w] = semi[u]
            }
        }
        val s = semi[w]
        bucketNext[w] = bucketHead[s]
        bucketHead[s] = w
        val p = parent[w]
        ancestor[w] = p
        var v = bucketHead[p]
        bucketHead[p] = -1
        while (v != -1) {
            val u = dominatorTreeEval(v, ancestor, label, semi, path)
            dominator[v] = if (semi[u] < semi[v]) u else p
            v = bucketNext[v]
        }
    }
    for (w in 1 until count) {
        if (dominator[w] != semi[w]) {
            dominator[w] = dominator[dominator[w]]
        }
    }
    val result = IntArray(n)
    result.fill(-1)
    for (w in 1 until count) {
        result[vertex[w]] = vertex[dominator[w]]
    }
    return result
}

// vertex with the minimal semi on the compressed path above v
private fun dominatorTreeEval(v: Int, ancestor: IntArray, label: IntArray, semi: IntArray, path: IntArray): Int {
    if (ancestor[v] == -1) {
        return v
    }
    var size = 0
    var current = v
    while (ancestor[ancestor[current]] != -1) {
        path[size++] = current
        current = ancestor[current]
    }
    while (size > 0) {
        val x = path[--size]
        val a = ancestor[x]
        if (semi[label[a]] < semi[label[x]]) {
            label[x] = label[a]
        }
        ancestor[x] = ancestor[a]
    }
    return label[v]
}
