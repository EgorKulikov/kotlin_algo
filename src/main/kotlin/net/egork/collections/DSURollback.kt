package net.egork.collections

/**
 * Disjoint set union with undo: union by size, no path compression, so `find` is O(log n) worst case
 * and every successful union can be reverted in O(1).
 * Usage: `val cp = dsu.save(); ...unions...; dsu.rollback(cp)`.
 */
class DSURollback(n: Int) {
    private val parent = IntArray(n) { it }
    // valid for roots; a vertex keeps the size it had when it was attached
    private val sz = IntArray(n) { 1 }
    var setCount = n
        private set
    // attached roots in order of attachment
    private var history = IntArray(maxOf(n, 1))
    private var historySize = 0

    val length: Int get() = parent.size

    fun find(v: Int): Int {
        var x = v
        while (parent[x] != x) {
            x = parent[x]
        }
        return x
    }

    fun same(a: Int, b: Int): Boolean = find(a) == find(b)

    /** Size of the set containing [v], O(log n). */
    fun size(v: Int): Int = sz[find(v)]

    /** Merges the sets of [a] and [b]; returns `false` (and records nothing) if they were already the same set. */
    fun union(a: Int, b: Int): Boolean {
        var x = find(a)
        var y = find(b)
        if (x == y) {
            return false
        }
        if (sz[x] < sz[y]) {
            val t = x
            x = y
            y = t
        }
        sz[x] += sz[y]
        parent[y] = x
        if (historySize == history.size) {
            history = history.copyOf(2 * historySize)
        }
        history[historySize++] = y
        setCount--
        return true
    }

    /** Checkpoint: the number of successful unions so far. */
    fun save(): Int = historySize

    /** Undoes the most recent unions until only [checkpoint] of them remain. */
    fun rollback(checkpoint: Int) {
        while (historySize > checkpoint) {
            val y = history[--historySize]
            sz[parent[y]] -= sz[y]
            parent[y] = y
            setCount++
        }
    }
}
