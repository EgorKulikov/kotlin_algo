package net.egork.graph

/**
 * Bridges and 2-edge-connected components of an undirected graph (parallel edges and self-loops are allowed; a
 * doubled edge is not a bridge). Iterative DFS, O(n + m).
 *
 * Edge ids are the ids of [BidirectionalGraph]: an undirected edge consists of two directed halves `e` and
 * `graph.transposed(e)`.
 * - [isBridge]: indexed by edge id, set for both halves of a bridge.
 * - [bridges]: for every bridge the id that `addEdge` returned (the smaller of its two ids), in increasing order.
 * - [component]: 0-based id of the 2-edge-connected component of every vertex; [componentCount]: their number.
 */
class TwoEdgeConnectedComponents(private val graph: BidirectionalGraph) {
    val isBridge: BooleanArray
    val bridges: IntArray
    val component: IntArray
    val componentCount: Int

    init {
        val n = graph.vertexCount
        val m = graph.edgeCount
        isBridge = BooleanArray(m)
        component = IntArray(n)
        val enter = IntArray(n)
        val low = IntArray(n)
        val cursor = IntArray(n)
        val parentEdge = IntArray(n)
        val stack = IntArray(n)
        enter.fill(-1)
        var timer = 0
        var bridgeCount = 0
        for (root in 0 until n) {
            if (enter[root] != -1) {
                continue
            }
            enter[root] = timer
            low[root] = timer++
            parentEdge[root] = -1
            cursor[root] = graph.firstOutbound(root)
            stack[0] = root
            var size = 1
            while (size > 0) {
                val vertex = stack[size - 1]
                val edge = cursor[vertex]
                if (edge == -1) {
                    size--
                    if (size > 0) {
                        val up = stack[size - 1]
                        if (low[vertex] < low[up]) {
                            low[up] = low[vertex]
                        }
                        if (low[vertex] > enter[up]) {
                            isBridge[parentEdge[vertex]] = true
                            isBridge[graph.transposed(parentEdge[vertex])] = true
                            bridgeCount++
                        }
                    }
                    continue
                }
                cursor[vertex] = graph.nextOutbound(edge)
                if (parentEdge[vertex] != -1 && edge == graph.transposed(parentEdge[vertex])) {
                    continue
                }
                val to = graph.destination(edge)
                if (enter[to] == -1) {
                    enter[to] = timer
                    low[to] = timer++
                    parentEdge[to] = edge
                    cursor[to] = graph.firstOutbound(to)
                    stack[size++] = to
                } else if (enter[to] < low[vertex]) {
                    low[vertex] = enter[to]
                }
            }
        }
        bridges = IntArray(bridgeCount)
        var at = 0
        for (edge in 0 until m) {
            if (isBridge[edge] && edge < graph.transposed(edge)) {
                bridges[at++] = edge
            }
        }
        component.fill(-1)
        var count = 0
        for (root in 0 until n) {
            if (component[root] != -1) {
                continue
            }
            component[root] = count
            stack[0] = root
            var size = 1
            while (size > 0) {
                val vertex = stack[--size]
                var edge = graph.firstOutbound(vertex)
                while (edge != -1) {
                    if (!isBridge[edge]) {
                        val to = graph.destination(edge)
                        if (component[to] == -1) {
                            component[to] = count
                            stack[size++] = to
                        }
                    }
                    edge = graph.nextOutbound(edge)
                }
            }
            count++
        }
        componentCount = count
    }

    /**
     * The bridge tree (a forest if the graph is disconnected): one vertex per component, and for the i-th bridge of
     * [bridges] the undirected edge with id `2 * i` between the components of its ends.
     */
    fun buildTree(): BidirectionalGraph {
        val tree = BidirectionalGraph(componentCount, bridges.size)
        for (edge in bridges) {
            tree.addSimpleEdge(component[graph.source(edge)], component[graph.destination(edge)])
        }
        return tree
    }
}
