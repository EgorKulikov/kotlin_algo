package net.egork.collections.set

import net.egork.collections.map.EHashMap

class MultiSet<K>(underlying: MutableMap<K, Int>) : Iterable<K> {
    private val map: MutableMap<K, Int> = underlying
    var size = 0
        private set

    constructor() : this(EHashMap<K, Int>())

    val entryCount: Int
        get() = map.size

    val isEmpty: Boolean
        get() = size == 0

    fun contains(key: K): Boolean {
        return map.containsKey(key)
    }

    fun add(key: K): Int {
        val value = (map[key] ?: 0) + 1
        size++
        map[key] = value
        return value
    }

    fun add(key: K, count: Int): Int {
        val value = (map[key] ?: 0) + count
        size += count
        map[key] = value
        return value
    }

    fun remove(key: K): Int {
        val value = (map[key] ?: return 0) - 1
        size--
        if (value == 0) {
            map.remove(key)
        } else {
            map[key] = value
        }
        return value + 1
    }

    fun removeAll(key: K): Int {
        val value = map.remove(key)!!
        size -= value
        return value
    }

    fun get(key: K): Int {
        return map[key] ?: 0
    }

    fun clear() {
        map.clear()
        size = 0
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val multiSet = other as MultiSet<*>
        return map == multiSet.map
    }

    override fun hashCode(): Int {
        return map.hashCode()
    }

    override fun iterator(): MutableIterator<K> {
        return map.keys.iterator()
    }

    val underlying: MutableMap<K, Int>
        get() = map
}
