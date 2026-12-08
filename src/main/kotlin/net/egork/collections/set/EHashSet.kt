package net.egork.collections.set

import net.egork.collections.map.EHashMap
import java.util.AbstractSet

class EHashSet<E>(maxSize: Int) : AbstractSet<E>() {
    private val map: MutableMap<E, Any> = EHashMap<E, Any>(maxSize)

    constructor() : this(4)

    constructor(collection: Collection<E>) : this(collection.size) {
        addAll(collection)
    }

    override fun contains(element: E): Boolean {
        return map.containsKey(element)
    }

    override fun add(element: E): Boolean {
        if (element == null) {
            return false
        }
        return map.put(element, VALUE) == null
    }

    override fun remove(element: E): Boolean {
        if (element == null) {
            return false
        }
        return map.remove(element) != null
    }

    override fun clear() {
        map.clear()
    }

    override fun iterator(): MutableIterator<E> {
        return map.keys.iterator()
    }

    override val size: Int
        get() = map.size

    companion object {
        private val VALUE = Any()
    }
}
