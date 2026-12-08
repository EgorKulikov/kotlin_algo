package net.egork.collections

/**
 * Disjoint set union with additive `Long` potentials: `union(a, b, w)` records `pot(b) - pot(a) = w`,
 * `diff(a, b)` returns `pot(b) - pot(a)` for vertices of one set. Union by size + path compression,
 * amortised O(alpha(n)) per operation.
 */
class WeightedDSU(n: Int) {
    // parent index, or minus the set size for a root
    private val parent = IntArray(n) { -1 }
    // potential relative to the parent
    private val toParent = LongArray(n)
    var setCount = n
        private set

    val length: Int get() = parent.size

    /** Representative of the set of [v]; afterwards [potential] of `v` is relative to it. */
    fun find(v: Int): Int {
        var x = v
        var acc = 0L
        while (parent[x] >= 0) {
            acc += toParent[x]
            x = parent[x]
        }
        val root = x
        x = v
        while (parent[x] >= 0) {
            val next = parent[x]
            val step = toParent[x]
            parent[x] = root
            toParent[x] = acc
            acc -= step
            x = next
        }
        return root
    }

    /** `pot(v) - pot(find(v))`. */
    fun potential(v: Int): Long {
        find(v)
        return toParent[v]
    }

    fun size(v: Int): Int = -parent[find(v)]

    fun same(a: Int, b: Int): Boolean = find(a) == find(b)

    /** `pot(b) - pot(a)`; meaningful only when `same(a, b)`. */
    fun diff(a: Int, b: Int): Long = potential(b) - potential(a)

    /**
     * Records `pot(b) - pot(a) = w`. Returns `true` if two sets were merged; `false` if [a] and [b] were
     * already connected, in which case nothing changes (check `diff(a, b) == w` to detect a contradiction).
     */
    fun union(a: Int, b: Int, w: Long): Boolean {
        val ra = find(a)
        val rb = find(b)
        if (ra == rb) {
            return false
        }
        // potential of rb relative to ra
        var rel = toParent[a] + w - toParent[b]
        var small = rb
        var large = ra
        if (parent[small] < parent[large]) {
            small = ra
            large = rb
            rel = -rel
        }
        parent[large] += parent[small]
        parent[small] = large
        toParent[small] = rel
        setCount--
        return true
    }

    /** `true` unless [a] and [b] are connected with `pot(b) - pot(a) != w`. */
    fun consistent(a: Int, b: Int, w: Long): Boolean = !same(a, b) || diff(a, b) == w
}
