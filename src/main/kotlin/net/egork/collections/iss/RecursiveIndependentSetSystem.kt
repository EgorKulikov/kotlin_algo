package net.egork.collections.iss

import net.egork.collections.iss.IndependentSetSystem.Listener

class RecursiveIndependentSetSystem : IndependentSetSystem {
    private val color: IntArray
    private val rank: IntArray
    override var setCount: Int
        private set
    private var listener: Listener? = null

    constructor(size: Int) {
        color = IntArray(size)
        rank = IntArray(size)
        for (i in 0 until size) {
            color[i] = i
        }
        setCount = size
    }

    constructor(other: RecursiveIndependentSetSystem) {
        color = other.color.clone()
        rank = other.rank.clone()
        setCount = other.setCount
    }

    fun clear() {
        rank.fill(0)
        for (i in color.indices) {
            color[i] = i
        }
        setCount = color.size
    }

    override fun join(first: Int, second: Int): Boolean {
        var a = get(first)
        var b = get(second)
        if (a == b) {
            return false
        }
        if (rank[a] < rank[b]) {
            val temp = a
            a = b
            b = temp
        } else if (rank[a] == rank[b]) {
            rank[a]++
        }
        setCount--
        color[b] = a
        listener?.joined(b, a)
        return true
    }

    override fun get(index: Int): Int {
        var root = index
        var start = index
        while (color[root] != root) {
            root = color[root]
        }
        while (start != root) {
            val next = color[start]
            color[start] = root
            start = next
        }
        return root
    }

    override fun setListener(listener: Listener?) {
        this.listener = listener
    }
}
