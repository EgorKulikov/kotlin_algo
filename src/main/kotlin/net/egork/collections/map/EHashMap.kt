package net.egork.collections.map

import java.util.AbstractMap
import java.util.AbstractSet
import java.util.Random

open class EHashMap<E, V>(maxSize: Int) : AbstractMap<E, V>() {
    private var entryCount = 0
    private var data: Array<HashEntry<E, V>?>
    private var capacity = 0
    private val entrySet: MutableSet<MutableMap.MutableEntry<E, V>>

    constructor() : this(4)

    constructor(map: Map<E, V>) : this(map.size) {
        putAll(map)
    }

    init {
        capacity = Integer.highestOneBit(4 * maxSize)
        data = arrayOfNulls(capacity)
        entrySet = object : AbstractSet<MutableMap.MutableEntry<E, V>>() {
            override fun iterator(): MutableIterator<MutableMap.MutableEntry<E, V>> {
                return object : MutableIterator<MutableMap.MutableEntry<E, V>> {
                    private var last: HashEntry<E, V>? = null
                    private var current: HashEntry<E, V>? = null
                    private var base: HashEntry<E, V>? = null
                    private var lastIndex = -1
                    private var index = -1

                    override fun hasNext(): Boolean {
                        if (current == null) {
                            index++
                            while (index < capacity) {
                                if (data[index] != null) {
                                    current = data[index]
                                    base = current
                                    break
                                }
                                index++
                            }
                        }
                        return current != null
                    }

                    override fun next(): MutableMap.MutableEntry<E, V> {
                        if (!hasNext()) {
                            throw NoSuchElementException()
                        }
                        val result = current!!
                        last = result
                        lastIndex = index
                        current = result.next
                        if (base!!.next !== result) {
                            base = base!!.next
                        }
                        return result
                    }

                    override fun remove() {
                        val last = this.last ?: throw IllegalStateException()
                        entryCount--
                        if (base === last) {
                            data[lastIndex] = last.next
                        } else {
                            base!!.next = last.next
                        }
                    }
                }
            }

            override val size: Int
                get() = entryCount
        }
    }

    private fun setCapacity(size: Int) {
        capacity = Integer.highestOneBit(4 * size)
        data = arrayOfNulls(capacity)
    }

    override val entries: MutableSet<MutableMap.MutableEntry<E, V>>
        get() = entrySet

    override fun clear() {
        data.fill(null)
        entryCount = 0
    }

    private fun index(o: Any): Int {
        return getHash(o.hashCode()) and (capacity - 1)
    }

    private fun getHash(h: Int): Int {
        var result = h
        for (i in shifts) {
            result = result xor (h ushr i)
        }
        return result
    }

    override fun remove(key: E): V? {
        if (key == null) {
            return null
        }
        val index = index(key)
        var current = data[index]
        var last: HashEntry<E, V>? = null
        while (current != null) {
            if (current.key == key) {
                if (last == null) {
                    data[index] = current.next
                } else {
                    last.next = current.next
                }
                entryCount--
                return current.v
            }
            last = current
            current = current.next
        }
        return null
    }

    override fun put(key: E, value: V): V? {
        if (key == null) {
            return null
        }
        var index = index(key)
        var current = data[index]
        if (current != null) {
            while (true) {
                if (current!!.key == key) {
                    val oldValue = current.v
                    current.v = value
                    return oldValue
                }
                current = current.next ?: break
            }
        }
        if (current == null) {
            data[index] = HashEntry(key, value)
        } else {
            current.next = HashEntry(key, value)
        }
        entryCount++
        if (2 * entryCount > capacity) {
            val oldData = data
            setCapacity(entryCount)
            for (oldEntry in oldData) {
                var entry = oldEntry
                while (entry != null) {
                    val next = entry.next
                    index = index(entry.key as Any)
                    entry.next = data[index]
                    data[index] = entry
                    entry = next
                }
            }
        }
        return null
    }

    override fun get(key: E): V? {
        if (key == null) {
            return null
        }
        var current = data[index(key)]
        while (current != null) {
            if (current.key == key) {
                return current.v
            }
            current = current.next
        }
        return null
    }

    override fun containsKey(key: E): Boolean {
        if (key == null) {
            return false
        }
        var current = data[index(key)]
        while (current != null) {
            if (current.key == key) {
                return true
            }
            current = current.next
        }
        return false
    }

    override val size: Int
        get() = entryCount

    private class HashEntry<E, V>(override val key: E, var v: V) : MutableMap.MutableEntry<E, V> {
        var next: HashEntry<E, V>? = null

        override val value: V
            get() = v

        override fun setValue(newValue: V): V {
            val oldValue = v
            v = newValue
            return oldValue
        }
    }

    companion object {
        private val shifts = IntArray(10)

        init {
            val random = Random(System.currentTimeMillis())
            for (i in 0 until 10) {
                shifts[i] = 1 + 3 * i + random.nextInt(3)
            }
        }
    }
}
