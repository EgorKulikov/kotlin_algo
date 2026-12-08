package net.egork.graph

/**
 * Heavy-light decomposition of a tree rooted at [root] (vertices are 0-based).
 *
 * The tree is a [Graph] whose edges are given either in both directions (e.g. a [BidirectionalGraph]) or only from
 * parent to child. Every vertex gets a [position] in `[0, n)` such that every heavy chain and every subtree occupy a
 * contiguous range of positions, so values kept in any segment tree / Fenwick tree indexed by position can be
 * queried on paths and subtrees. Built iteratively in O(n); [lca], [kthAncestor], [kthOnPath] and the path
 * decompositions take O(log n) and produce O(log n) ranges.
 *
 * - [parent]: parent of a vertex, -1 for the root; [depth]: number of edges to the root; [size]: subtree size.
 * - [head]: topmost vertex of the heavy chain of a vertex.
 * - [order]: inverse of [position] (`order[position[v]] == v`), a DFS preorder of the tree.
 * - subtree of `v` is the half-open position range `[position[v], position[v] + size[v])`.
 */
class HeavyLightDecomposition(graph: Graph, val root: Int) {
    val parent: IntArray
    val depth: IntArray
    val size: IntArray
    val head: IntArray
    val position: IntArray
    val order: IntArray

    constructor(graph: Graph) : this(graph, 0)

    init {
        val n = graph.vertexCount
        parent = IntArray(n)
        depth = IntArray(n)
        size = IntArray(n)
        head = IntArray(n)
        position = IntArray(n)
        order = IntArray(n)
        val queue = IntArray(n)
        val heavy = IntArray(n)
        parent[root] = -1
        queue[0] = root
        var tail = 1
        var at = 0
        while (at < tail) {
            val vertex = queue[at++]
            size[vertex] = 1
            heavy[vertex] = -1
            var edge = graph.firstOutbound(vertex)
            while (edge != -1) {
                val to = graph.destination(edge)
                if (to != parent[vertex]) {
                    parent[to] = vertex
                    depth[to] = depth[vertex] + 1
                    queue[tail++] = to
                }
                edge = graph.nextOutbound(edge)
            }
        }
        for (i in tail - 1 downTo 1) {
            val vertex = queue[i]
            val up = parent[vertex]
            size[up] += size[vertex]
            if (heavy[up] == -1 || size[heavy[up]] < size[vertex]) {
                heavy[up] = vertex
            }
        }
        head[root] = root
        position[root] = 0
        for (i in 0 until tail) {
            val vertex = queue[i]
            order[position[vertex]] = vertex
            val down = heavy[vertex]
            if (down == -1) {
                continue
            }
            head[down] = head[vertex]
            position[down] = position[vertex] + 1
            var next = position[down] + size[down]
            var edge = graph.firstOutbound(vertex)
            while (edge != -1) {
                val to = graph.destination(edge)
                if (to != parent[vertex] && to != down) {
                    head[to] = to
                    position[to] = next
                    next += size[to]
                }
                edge = graph.nextOutbound(edge)
            }
        }
    }

    /** Lowest common ancestor of [first] and [second], O(log n). */
    fun lca(first: Int, second: Int): Int {
        var a = first
        var b = second
        while (head[a] != head[b]) {
            if (position[a] > position[b]) {
                a = parent[head[a]]
            } else {
                b = parent[head[b]]
            }
        }
        return if (position[a] < position[b]) a else b
    }

    /** Number of edges on the path between [first] and [second]. */
    fun distance(first: Int, second: Int): Int {
        return depth[first] + depth[second] - 2 * depth[lca(first, second)]
    }

    /** Ancestor of [vertex] that is [k] edges above it (`k == 0` is the vertex itself), -1 if there is none. */
    fun kthAncestor(vertex: Int, k: Int): Int {
        if (k < 0 || k > depth[vertex]) {
            return -1
        }
        var current = vertex
        var remaining = k
        while (true) {
            val onChain = position[current] - position[head[current]]
            if (remaining <= onChain) {
                return order[position[current] - remaining]
            }
            remaining -= onChain + 1
            current = parent[head[current]]
        }
    }

    /** Vertex number [k] (0-based, `k == 0` is [from]) on the path from [from] to [to], -1 if the path is shorter. */
    fun kthOnPath(from: Int, to: Int, k: Int): Int {
        val top = lca(from, to)
        val up = depth[from] - depth[top]
        if (k <= up) {
            return kthAncestor(from, k)
        }
        val remaining = up + depth[to] - depth[top] - k
        if (remaining < 0) {
            return -1
        }
        return kthAncestor(to, remaining)
    }

    /** Whether [ancestor] lies on the path from the root to [vertex] (a vertex is an ancestor of itself). */
    fun isAncestor(ancestor: Int, vertex: Int): Boolean {
        return position[ancestor] <= position[vertex] && position[vertex] < position[ancestor] + size[ancestor]
    }

    /** Start (inclusive) of the position range of the subtree of [vertex]. */
    fun subtreeFrom(vertex: Int): Int {
        return position[vertex]
    }

    /** End (exclusive) of the position range of the subtree of [vertex]. */
    fun subtreeTo(vertex: Int): Int {
        return position[vertex] + size[vertex]
    }

    /**
     * Splits the path between [first] and [second] into O(log n) disjoint half-open position ranges and calls
     * `action(from, to)` for each range `[from, to)`, in no particular order (use it for commutative operations).
     * With `includeLca == false` the position of the lca is left out: this is the form for values stored on edges,
     * where the value of the edge (parent[v], v) is kept at `position[v]`.
     */
    inline fun forEachPathRange(first: Int, second: Int, includeLca: Boolean, action: (Int, Int) -> Unit) {
        var a = first
        var b = second
        while (head[a] != head[b]) {
            if (position[a] > position[b]) {
                action(position[head[a]], position[a] + 1)
                a = parent[head[a]]
            } else {
                action(position[head[b]], position[b] + 1)
                b = parent[head[b]]
            }
        }
        val from = minOf(position[a], position[b]) + (if (includeLca) 0 else 1)
        val to = maxOf(position[a], position[b]) + 1
        if (from < to) {
            action(from, to)
        }
    }

    /**
     * Same as [forEachPathRange], but the ranges are reported in the order in which the path from [from] to [to]
     * visits them: `action(l, r, reversed)` gets the half-open position range `[l, r)`; when `reversed` is true the
     * path walks it from position `r - 1` down to `l` (the part going up), otherwise from `l` up to `r - 1`.
     * For non-commutative operations.
     */
    inline fun forEachOrderedPathRange(from: Int, to: Int, includeLca: Boolean, action: (Int, Int, Boolean) -> Unit) {
        var a = from
        var b = to
        val down = IntArray(64)
        var count = 0
        while (head[a] != head[b]) {
            if (position[a] > position[b]) {
                action(position[head[a]], position[a] + 1, true)
                a = parent[head[a]]
            } else {
                down[count++] = position[head[b]]
                down[count++] = position[b] + 1
                b = parent[head[b]]
            }
        }
        val skip = if (includeLca) 0 else 1
        if (position[a] > position[b]) {
            if (position[b] + skip <= position[a]) {
                action(position[b] + skip, position[a] + 1, true)
            }
        } else {
            if (position[a] + skip <= position[b]) {
                action(position[a] + skip, position[b] + 1, false)
            }
        }
        while (count > 0) {
            count -= 2
            action(down[count], down[count + 1], false)
        }
    }
}
