package net.egork.collections.map

import java.util.TreeMap

class TreeCounter<K> : TreeMap<K, Long>() {
    fun add(key: K) {
        put(key, get(key) + 1)
    }

    fun add(key: K, delta: Long) {
        put(key, get(key) + delta)
    }

    override fun get(key: K): Long {
        if (containsKey(key)) {
            return super.get(key)!!
        }
        return 0L
    }
}
