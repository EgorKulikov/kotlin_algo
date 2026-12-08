package net.egork.graph

/**
 * Maximum matching in an arbitrary undirected graph: Edmonds' blossom algorithm with a greedy start, O(n^3) in the
 * worst case. Every edge of [graph] is treated as undirected, whether it was added in one direction or in both;
 * self-loops are ignored. [mate] holds the vertex matched with every vertex (-1 if free), [size] the number of
 * matched pairs.
 */
class GeneralMatching(graph: Graph) {
    val mate: IntArray
    val size: Int
    private val start: IntArray
    private val adjacent: IntArray
    private val parent: IntArray
    private val base: IntArray
    private val used: BooleanArray
    private val inBlossom: BooleanArray
    private val lcaMark: IntArray
    private var lcaStamp = 0
    private val queue: IntArray

    init {
        val n = graph.vertexCount
        val m = graph.edgeCount
        start = IntArray(n + 1)
        for (edge in 0 until m) {
            if (!graph.isRemoved(edge)) {
                start[graph.source(edge) + 1]++
                start[graph.destination(edge) + 1]++
            }
        }
        for (i in 0 until n) {
            start[i + 1] += start[i]
        }
        adjacent = IntArray(start[n])
        val fill = start.copyOf(n)
        for (edge in 0 until m) {
            if (!graph.isRemoved(edge)) {
                val from = graph.source(edge)
                val to = graph.destination(edge)
                adjacent[fill[from]++] = to
                adjacent[fill[to]++] = from
            }
        }
        mate = IntArray(n)
        mate.fill(-1)
        parent = IntArray(n)
        base = IntArray(n)
        used = BooleanArray(n)
        inBlossom = BooleanArray(n)
        lcaMark = IntArray(n)
        queue = IntArray(n)
        var count = 0
        for (v in 0 until n) {
            if (mate[v] == -1) {
                for (i in start[v] until start[v + 1]) {
                    val to = adjacent[i]
                    if (to != v && mate[to] == -1) {
                        mate[v] = to
                        mate[to] = v
                        count++
                        break
                    }
                }
            }
        }
        for (root in 0 until n) {
            if (mate[root] != -1) {
                continue
            }
            var v = findPath(root)
            if (v != -1) {
                count++
            }
            while (v != -1) {
                val previous = parent[v]
                val next = mate[previous]
                mate[v] = previous
                mate[previous] = v
                v = next
            }
        }
        size = count
    }

    private fun lca(first: Int, second: Int): Int {
        var a = first
        var b = second
        lcaStamp++
        while (true) {
            a = base[a]
            lcaMark[a] = lcaStamp
            if (mate[a] == -1) {
                break
            }
            a = parent[mate[a]]
        }
        while (true) {
            b = base[b]
            if (lcaMark[b] == lcaStamp) {
                return b
            }
            b = parent[mate[b]]
        }
    }

    private fun markPath(from: Int, top: Int, firstChild: Int) {
        var v = from
        var child = firstChild
        while (base[v] != top) {
            inBlossom[base[v]] = true
            inBlossom[base[mate[v]]] = true
            parent[v] = child
            child = mate[v]
            v = parent[mate[v]]
        }
    }

    private fun findPath(root: Int): Int {
        val n = mate.size
        used.fill(false)
        parent.fill(-1)
        for (i in 0 until n) {
            base[i] = i
        }
        queue[0] = root
        var tail = 1
        var head = 0
        used[root] = true
        while (head < tail) {
            val v = queue[head++]
            for (i in start[v] until start[v + 1]) {
                val to = adjacent[i]
                if (base[v] == base[to] || mate[v] == to) {
                    continue
                }
                if (to == root || mate[to] != -1 && parent[mate[to]] != -1) {
                    val top = lca(v, to)
                    inBlossom.fill(false)
                    markPath(v, top, to)
                    markPath(to, top, v)
                    for (j in 0 until n) {
                        if (inBlossom[base[j]]) {
                            base[j] = top
                            if (!used[j]) {
                                used[j] = true
                                queue[tail++] = j
                            }
                        }
                    }
                } else if (parent[to] == -1) {
                    parent[to] = v
                    if (mate[to] == -1) {
                        return to
                    }
                    val next = mate[to]
                    used[next] = true
                    queue[tail++] = next
                }
            }
        }
        return -1
    }
}
