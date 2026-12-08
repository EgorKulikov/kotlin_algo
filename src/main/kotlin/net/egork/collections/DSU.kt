package net.egork.collections

/**
 * Disjoint set union over vertices `0 until n` with union by size and path compression;
 * amortised O(alpha(n)) per operation.
 */
class DSU(n: Int) {
    // parent index, or minus the set size for a root
    private val id = IntArray(n) { -1 }
    var setCount = n
        private set

    /** Number of vertices. */
    val length: Int get() = id.size

    /** Size of the set containing [v]. */
    fun size(v: Int): Int = -id[find(v)]

    /** Representative of the set containing [v]. */
    fun find(v: Int): Int {
        var root = v
        while (id[root] >= 0) {
            root = id[root]
        }
        var cur = v
        while (cur != root) {
            val next = id[cur]
            id[cur] = root
            cur = next
        }
        return root
    }

    fun same(a: Int, b: Int): Boolean = find(a) == find(b)

    /** Merges the sets of [a] and [b]; returns `false` if they were already the same set. */
    fun union(a: Int, b: Int): Boolean {
        var x = find(a)
        var y = find(b)
        if (x == y) {
            return false
        }
        if (id[x] > id[y]) {
            val t = x
            x = y
            y = t
        }
        id[x] += id[y]
        id[y] = x
        setCount--
        return true
    }

    /** Back to `n` singletons, O(n). */
    fun clear() {
        id.fill(-1)
        setCount = id.size
    }

    /** Representatives of all sets in increasing order, O(n). */
    fun roots(): IntArray {
        val res = IntArray(setCount)
        var at = 0
        for (i in id.indices) {
            if (id[i] < 0) {
                res[at++] = i
            }
        }
        return res
    }

    /** All sets, ordered by representative (as in [roots]); members of each set are increasing. O(n alpha(n)). */
    fun parts(): Array<IntArray> {
        val n = id.size
        val index = IntArray(n)
        var at = 0
        for (i in 0 until n) {
            if (id[i] < 0) {
                index[i] = at++
            }
        }
        val res = arrayOfNulls<IntArray>(at)
        val filled = IntArray(at)
        for (i in 0 until n) {
            if (id[i] < 0) {
                res[index[i]] = IntArray(-id[i])
            }
        }
        for (i in 0 until n) {
            val p = index[find(i)]
            res[p]!![filled[p]++] = i
        }
        @Suppress("UNCHECKED_CAST")
        return res as Array<IntArray>
    }
}
