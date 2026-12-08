package net.egork.collections

import net.egork.misc.Direction

/**
 * A node of a [NodeSegmentTree]: what is known about a segment, and the change that is still to be passed
 * to its children, if the tree is lazy. Everything has a default that does nothing, so a node overrides
 * only what it needs.
 *
 * Range add, range sum:
 * ```
 * class Node(var sum: Long = 0, var length: Int = 1, var add: Long = 0) : SegmentTreeNode<Node> {
 *     override fun update(left: Node, right: Node) {
 *         sum = left.sum + right.sum
 *         length = left.length + right.length
 *     }
 *     override fun accumulate(value: Node) {
 *         sum += value.add * length
 *         add += value.add
 *     }
 *     override fun resetDelta() {
 *         add = 0
 *     }
 * }
 * val tree = NodeSegmentTree(n, ::Node) { Node(a[it]) }
 * tree.update(from, to, Node(add = 5))
 * tree.query(from, to).sum
 * ```
 */
interface SegmentTreeNode<N : SegmentTreeNode<N>> {
    /** Makes this node what its children give together. Its own pending change is empty at this point. */
    fun update(left: N, right: N) {}

    /**
     * Applies the pending change of [value] to this node: to what it knows, and to its own pending change.
     * [value] is the parent when changes are pushed down, and the argument of [NodeSegmentTree.update].
     */
    fun accumulate(value: N) {}

    /** Forgets the pending change, after it was passed to the children. */
    fun resetDelta() {}
}

/**
 * Segment tree whose nodes are objects of the solution's own class, for when a `Long` per node
 * ([SegmentTree], [LazySegmentTree]) is not enough: several values per node, changes that are not a
 * number, descents that look at the nodes. Positions are 0-based, ranges are half-open `[from, to)` and
 * are cut to the tree. Every operation is O(log n).
 *
 * [create] makes an empty node; inner nodes are made by it and then [SegmentTreeNode.update]d, and so are
 * the results of [query]. [gen] makes the leaf of a position.
 *
 * Operations come in two kinds. The plain ones ([forEach], [binarySearch], [binarySearchIn]) only look at
 * the nodes. The `Mut` ones may change the nodes they are shown: the nodes above them are updated again
 * on the way back.
 */
class NodeSegmentTree<N : SegmentTreeNode<N>> private constructor(
    /** The number of positions. */
    val length: Int,
    private val create: () -> N,
    gen: ((Int) -> N)?,
    full: ((Int, Int) -> N)?
) {
    // a node is stored after its subtrees, the right child just before it: 2n - 1 nodes, the root is the last
    private val nodes = arrayOfNulls<Any>(if (length == 0) 1 else 2 * length - 1)
    private val root: Int get() = nodes.size - 1

    /** A tree of [n] empty leaves. */
    constructor(n: Int, create: () -> N) : this(n, create, null, null)

    /** A tree with the leaves [gen] makes for the positions, called once for each in order. */
    constructor(n: Int, create: () -> N, gen: (Int) -> N) : this(n, create, gen, null)

    init {
        if (length == 0) {
            nodes[0] = create()
        } else {
            init(root, 0, length, gen, full)
        }
    }

    private fun init(root: Int, left: Int, right: Int, gen: ((Int) -> N)?, full: ((Int, Int) -> N)?) {
        if (left + 1 == right) {
            nodes[root] = full?.invoke(left, right) ?: gen?.invoke(left) ?: create()
            return
        }
        val mid = (left + right) ushr 1
        val leftChild = root - 2 * (right - mid)
        val rightChild = root - 1
        init(leftChild, left, mid, gen, full)
        init(rightChild, mid, right, gen, full)
        val node = full?.invoke(left, right) ?: create()
        node.update(node(leftChild), node(rightChild))
        nodes[root] = node
    }

    @Suppress("UNCHECKED_CAST")
    private fun node(at: Int): N = nodes[at] as N

    private fun join(root: Int, mid: Int, right: Int) {
        node(root).update(node(root - 2 * (right - mid)), node(root - 1))
    }

    private fun pushDown(root: Int, mid: Int, right: Int) {
        val node = node(root)
        node(root - 2 * (right - mid)).accumulate(node)
        node(root - 1).accumulate(node)
        node.resetDelta()
    }

    // ---- single positions ----

    /** The leaf of the position, with everything pending applied. It is the tree's own node. */
    fun pointQuery(at: Int): N {
        checkPosition(at)
        var root = root
        var left = 0
        var right = length
        while (left + 1 < right) {
            val mid = (left + right) ushr 1
            pushDown(root, mid, right)
            if (at < mid) {
                root -= 2 * (right - mid)
                right = mid
            } else {
                root--
                left = mid
            }
        }
        return node(root)
    }

    /** Replaces the leaf of the position. */
    fun pointUpdate(at: Int, value: N) {
        checkPosition(at)
        pointUpdate(at, value, root, 0, length)
    }

    private fun pointUpdate(at: Int, value: N, root: Int, left: Int, right: Int) {
        if (left + 1 == right) {
            nodes[root] = value
            return
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        if (at < mid) {
            pointUpdate(at, value, root - 2 * (right - mid), left, mid)
        } else {
            pointUpdate(at, value, root - 1, mid, right)
        }
        join(root, mid, right)
    }

    /**
     * Calls [f] for every node that covers the position, from the root to the leaf. Each inner node is
     * updated from its children afterwards, so what [f] does to one has to be something its
     * [SegmentTreeNode.update] keeps.
     */
    fun pointThroughUpdate(at: Int, f: (N) -> Unit) {
        checkPosition(at)
        pointThroughUpdate(at, f, root, 0, length)
    }

    private fun pointThroughUpdate(at: Int, f: (N) -> Unit, root: Int, left: Int, right: Int) {
        if (left + 1 == right) {
            f(node(root))
            return
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        f(node(root))
        if (at < mid) {
            pointThroughUpdate(at, f, root - 2 * (right - mid), left, mid)
        } else {
            pointThroughUpdate(at, f, root - 1, mid, right)
        }
        join(root, mid, right)
    }

    private fun checkPosition(at: Int) {
        if (at < 0 || at >= length) {
            throw IndexOutOfBoundsException("position $at, length $length")
        }
    }

    // ---- ranges ----

    /** Applies the pending change of [value] to `[from, to)`, see [SegmentTreeNode.accumulate]. */
    fun update(from: Int, to: Int, value: N) {
        val start = maxOf(from, 0)
        val end = minOf(to, length)
        if (start < end) {
            update(root, 0, length, start, end, value)
        }
    }

    private fun update(root: Int, left: Int, right: Int, from: Int, to: Int, value: N) {
        if (left >= from && right <= to) {
            node(root).accumulate(value)
            return
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        if (from < mid) {
            update(root - 2 * (right - mid), left, mid, from, to, value)
        }
        if (to > mid) {
            update(root - 1, mid, right, from, to, value)
        }
        join(root, mid, right)
    }

    /**
     * What `[from, to)` gives together: a new node, updated from the parts of the range from left to
     * right; an empty node for an empty range. When the range is exactly one node of the tree (a single
     * position, for one), the result is that node itself: do not change it, and do not keep it over later
     * operations.
     */
    fun query(from: Int, to: Int): N {
        val start = maxOf(from, 0)
        val end = minOf(to, length)
        if (start >= end) {
            return create()
        }
        return query(root, 0, length, start, end, null)!!
    }

    private fun query(root: Int, left: Int, right: Int, from: Int, to: Int, result: N?): N? {
        if (left >= from && right <= to) {
            val node = node(root)
            if (result == null) {
                return node
            }
            val joined = create()
            joined.update(result, node)
            return joined
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        var current = result
        if (from < mid) {
            current = query(root - 2 * (right - mid), left, mid, from, to, current)
        }
        if (to > mid) {
            current = query(root - 1, mid, right, from, to, current)
        }
        return current
    }

    /** Calls [f] for the nodes that `[from, to)` is made of, from left to right. */
    fun forEach(from: Int, to: Int, f: (N) -> Unit) {
        val start = maxOf(from, 0)
        val end = minOf(to, length)
        if (start < end) {
            forEach(root, 0, length, start, end, f, false)
        }
    }

    /** [forEach] for an [f] that changes the nodes: the nodes above them are updated afterwards. */
    fun forEachMut(from: Int, to: Int, f: (N) -> Unit) {
        val start = maxOf(from, 0)
        val end = minOf(to, length)
        if (start < end) {
            forEach(root, 0, length, start, end, f, true)
        }
    }

    private fun forEach(root: Int, left: Int, right: Int, from: Int, to: Int, f: (N) -> Unit, mut: Boolean) {
        if (left >= from && right <= to) {
            f(node(root))
            return
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        if (from < mid) {
            forEach(root - 2 * (right - mid), left, mid, from, to, f, mut)
        }
        if (to > mid) {
            forEach(root - 1, mid, right, from, to, f, mut)
        }
        if (mut) {
            join(root, mid, right)
        }
    }

    // ---- descents ----

    /**
     * Goes down from the root: at every inner node [where] is shown its left and right children and says
     * which one to go to. [calc] gets the leaf this ends at and its position, and gives the result.
     *
     * The k-th one in a tree of counts:
     * ```
     * var k = k
     * tree.binarySearch({ left, _ -> if (k < left.count) Direction.LEFT else { k -= left.count; Direction.RIGHT } }) { _, at -> at }
     * ```
     */
    fun <R> binarySearch(where: (N, N) -> Direction, calc: (N, Int) -> R): R {
        var root = root
        var left = 0
        var right = length
        while (left + 1 < right) {
            val mid = (left + right) ushr 1
            pushDown(root, mid, right)
            val leftChild = root - 2 * (right - mid)
            if (where(node(leftChild), node(root - 1)) == Direction.LEFT) {
                root = leftChild
                right = mid
            } else {
                root--
                left = mid
            }
        }
        return calc(node(root), left)
    }

    /** [binarySearch] where [where] is also told the first position of the right child. */
    fun <R> binarySearchWithMid(where: (N, N, Int) -> Direction, calc: (N, Int) -> R): R =
        search(root, 0, length, where, calc)

    private fun <R> search(start: Int, from: Int, to: Int, where: (N, N, Int) -> Direction, calc: (N, Int) -> R): R {
        var root = start
        var left = from
        var right = to
        while (left + 1 < right) {
            val mid = (left + right) ushr 1
            pushDown(root, mid, right)
            val leftChild = root - 2 * (right - mid)
            if (where(node(leftChild), node(root - 1), mid) == Direction.LEFT) {
                root = leftChild
                right = mid
            } else {
                root--
                left = mid
            }
        }
        return calc(node(root), left)
    }

    /**
     * [binarySearch] that may change what it goes through: [where] is shown the node and its left and
     * right children, [calc] the leaf, and every node on the way is updated from its children afterwards.
     */
    fun <R> binarySearchMut(where: (N, N, N) -> Direction, calc: (N, Int) -> R): R =
        searchMut(root, 0, length, { node, left, right, _ -> where(node, left, right) }, calc)

    /** [binarySearchMut] where [where] is also told the first position of the right child. */
    fun <R> binarySearchMutWithMid(where: (N, N, N, Int) -> Direction, calc: (N, Int) -> R): R =
        searchMut(root, 0, length, where, calc)

    private fun <R> searchMut(root: Int, left: Int, right: Int, where: (N, N, N, Int) -> Direction, calc: (N, Int) -> R): R {
        if (left + 1 == right) {
            return calc(node(root), left)
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        val leftChild = root - 2 * (right - mid)
        val rightChild = root - 1
        val result = if (where(node(root), node(leftChild), node(rightChild), mid) == Direction.LEFT) {
            searchMut(leftChild, left, mid, where, calc)
        } else {
            searchMut(rightChild, mid, right, where, calc)
        }
        join(root, mid, right)
        return result
    }

    /**
     * The first position of `[from, to)` that [accept] holds for, where [accept] of a node says whether
     * its segment has such a position: [calc] of its leaf and the position, or null if there is none.
     * [accept] is called for nodes inside the range only, left to right, so it may also count what it
     * turns down.
     *
     * The first `i >= from` with `a[i] >= x` in a tree of maximums:
     * `tree.binarySearchIn(from, n, { it.max >= x }) { _, at -> at } ?: n`.
     */
    fun <R> binarySearchIn(from: Int, to: Int, accept: (N) -> Boolean, calc: (N, Int) -> R): R? =
        searchIn(from, to, accept, calc, rtl = false, mut = false)

    /** [binarySearchIn] for the last position: nodes are looked at from right to left. */
    fun <R> binarySearchInRtl(from: Int, to: Int, accept: (N) -> Boolean, calc: (N, Int) -> R): R? =
        searchIn(from, to, accept, calc, rtl = true, mut = false)

    /** [binarySearchIn] where [accept] and [calc] may change the nodes they are shown. */
    fun <R> binarySearchInMut(from: Int, to: Int, accept: (N) -> Boolean, calc: (N, Int) -> R): R? =
        searchIn(from, to, accept, calc, rtl = false, mut = true)

    /** [binarySearchInRtl] where [accept] and [calc] may change the nodes they are shown. */
    fun <R> binarySearchInMutRtl(from: Int, to: Int, accept: (N) -> Boolean, calc: (N, Int) -> R): R? =
        searchIn(from, to, accept, calc, rtl = true, mut = true)

    private fun <R> searchIn(from: Int, to: Int, accept: (N) -> Boolean, calc: (N, Int) -> R, rtl: Boolean, mut: Boolean): R? {
        val start = maxOf(from, 0)
        val end = minOf(to, length)
        if (start >= end) {
            return null
        }
        val result = searchIn(root, 0, length, start, end, accept, calc, rtl, mut)
        @Suppress("UNCHECKED_CAST")
        return if (result === NOT_FOUND) null else result as R
    }

    private fun <R> searchIn(
        root: Int, left: Int, right: Int, from: Int, to: Int,
        accept: (N) -> Boolean, calc: (N, Int) -> R, rtl: Boolean, mut: Boolean
    ): Any? {
        if (left >= from && right <= to) {
            if (!accept(node(root))) {
                return NOT_FOUND
            }
            return if (mut) {
                searchMut(root, left, right, { _, leftNode, rightNode, _ ->
                    if (rtl) {
                        if (accept(rightNode)) Direction.RIGHT else Direction.LEFT
                    } else {
                        if (accept(leftNode)) Direction.LEFT else Direction.RIGHT
                    }
                }, calc)
            } else {
                search(root, left, right, { leftNode, rightNode, _ ->
                    if (rtl) {
                        if (accept(rightNode)) Direction.RIGHT else Direction.LEFT
                    } else {
                        if (accept(leftNode)) Direction.LEFT else Direction.RIGHT
                    }
                }, calc)
            }
        }
        val mid = (left + right) ushr 1
        pushDown(root, mid, right)
        val leftChild = root - 2 * (right - mid)
        val rightChild = root - 1
        var result: Any? = NOT_FOUND
        if (rtl) {
            if (to > mid) {
                result = searchIn(rightChild, mid, right, from, to, accept, calc, rtl, mut)
            }
            if (result === NOT_FOUND && from < mid) {
                result = searchIn(leftChild, left, mid, from, to, accept, calc, rtl, mut)
            }
        } else {
            if (from < mid) {
                result = searchIn(leftChild, left, mid, from, to, accept, calc, rtl, mut)
            }
            if (result === NOT_FOUND && to > mid) {
                result = searchIn(rightChild, mid, right, from, to, accept, calc, rtl, mut)
            }
        }
        if (mut) {
            join(root, mid, right)
        }
        return result
    }

    companion object {
        private val NOT_FOUND = Any()

        /**
         * A tree where [node] makes every node, inner ones included, from the segment `[left, right)` it
         * covers; an inner one is then updated from its children.
         */
        fun <N : SegmentTreeNode<N>> full(n: Int, create: () -> N, node: (Int, Int) -> N): NodeSegmentTree<N> =
            NodeSegmentTree(n, create, null, node)
    }
}
