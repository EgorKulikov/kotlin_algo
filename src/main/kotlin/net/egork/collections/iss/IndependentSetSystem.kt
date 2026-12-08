package net.egork.collections.iss

interface IndependentSetSystem {
    fun join(first: Int, second: Int): Boolean

    fun get(index: Int): Int

    val setCount: Int

    fun setListener(listener: Listener?)

    fun interface Listener {
        fun joined(joinedRoot: Int, root: Int)
    }
}
