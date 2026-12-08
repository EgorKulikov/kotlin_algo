package net.egork.graph

/**
 * Articulation points, biconnected components (blocks) and the block-cut tree of an undirected graph (parallel
 * edges and self-loops are allowed). Iterative DFS, O(n + m).
 *
 * A block is a maximal set of vertices that stays connected after removal of any single vertex; an isolated vertex
 * forms a block of its own, two vertices joined by a bridge form a block.
 * - [isCutPoint] / [cutPoints]: the articulation points (the latter in increasing order).
 * - Nodes of the block-cut tree: nodes `[0, cutPoints.size)` are the articulation points (node `i` is
 *   `cutPoints[i]`), nodes `[cutPoints.size, nodeCount)` are the blocks; [blockCount] is the number of blocks.
 * - [vertexNode]: the node of a vertex: its own node for an articulation point, otherwise the only block with it.
 * - [nodeVertices]: vertices of a node (the single vertex for a cut node, all vertices of a block otherwise,
 *   articulation points included, in no particular order).
 * - [tree]: the block-cut tree (a forest if the graph is disconnected): a cut node is joined with every block
 *   that contains it.
 */
class BlockCutTree(private val graph: BidirectionalGraph) {
    val isCutPoint: BooleanArray
    val cutPoints: IntArray
    val blockCount: Int
    val nodeCount: Int
    val vertexNode: IntArray
    val nodeVertices: Array<IntArray>
    val tree: BidirectionalGraph
    private val enter: IntArray
    private val lowerBlock: IntArray

    init {
        val n = graph.vertexCount
        isCutPoint = BooleanArray(n)
        enter = IntArray(n)
        lowerBlock = IntArray(n)
        val low = IntArray(n)
        val cursor = IntArray(n)
        val parentEdge = IntArray(n)
        val stack = IntArray(n)
        val pending = IntArray(n)
        val closed = IntArray(n)
        val blockStart = IntArray(n + 1)
        val blockVertices = IntArray(2 * n)
        enter.fill(-1)
        lowerBlock.fill(-1)
        var timer = 0
        var blocks = 0
        var total = 0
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
            var pendingSize = 0
            while (size > 0) {
                val vertex = stack[size - 1]
                val edge = cursor[vertex]
                if (edge == -1) {
                    size--
                    if (size == 0) {
                        if (closed[vertex] == 0) {
                            blockVertices[total++] = vertex
                            blockStart[++blocks] = total
                        }
                        continue
                    }
                    val up = stack[size - 1]
                    if (low[vertex] < low[up]) {
                        low[up] = low[vertex]
                    }
                    if (low[vertex] >= enter[up]) {
                        closed[up]++
                        while (true) {
                            val current = pending[--pendingSize]
                            blockVertices[total++] = current
                            lowerBlock[current] = blocks
                            if (current == vertex) {
                                break
                            }
                        }
                        blockVertices[total++] = up
                        blockStart[++blocks] = total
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
                    pending[pendingSize++] = to
                    stack[size++] = to
                } else if (enter[to] < low[vertex]) {
                    low[vertex] = enter[to]
                }
            }
        }
        var cutCount = 0
        for (i in 0 until n) {
            if (closed[i] >= (if (parentEdge[i] == -1) 2 else 1)) {
                isCutPoint[i] = true
                cutCount++
            }
        }
        cutPoints = IntArray(cutCount)
        vertexNode = IntArray(n)
        cutCount = 0
        for (i in 0 until n) {
            if (isCutPoint[i]) {
                vertexNode[i] = cutCount
                cutPoints[cutCount++] = i
            }
        }
        blockCount = blocks
        nodeCount = cutCount + blocks
        var treeEdges = 0
        for (i in 0 until total) {
            if (isCutPoint[blockVertices[i]]) {
                treeEdges++
            }
        }
        tree = BidirectionalGraph(nodeCount, treeEdges)
        nodeVertices = Array(nodeCount) { node ->
            if (node < cutCount) {
                intArrayOf(cutPoints[node])
            } else {
                blockVertices.copyOfRange(blockStart[node - cutCount], blockStart[node - cutCount + 1])
            }
        }
        for (block in 0 until blocks) {
            for (i in blockStart[block] until blockStart[block + 1]) {
                val vertex = blockVertices[i]
                if (isCutPoint[vertex]) {
                    tree.addSimpleEdge(vertexNode[vertex], cutCount + block)
                } else {
                    vertexNode[vertex] = cutCount + block
                }
            }
        }
    }

    /** Whether a node of the block-cut tree is an articulation point (as opposed to a block). */
    fun isCutNode(node: Int): Boolean {
        return node < cutPoints.size
    }

    /** The block node that the edge with the given id (either half) belongs to; -1 for a self-loop. */
    fun edgeNode(edge: Int): Int {
        val from = graph.source(edge)
        val to = graph.destination(edge)
        if (from == to) {
            return -1
        }
        return cutPoints.size + lowerBlock[if (enter[from] > enter[to]) from else to]
    }
}
