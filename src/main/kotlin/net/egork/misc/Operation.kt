package net.egork.misc

interface Operation<V> : () -> V {
    fun operation(first: V, second: V): V
}
