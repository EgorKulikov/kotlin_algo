package net.egork.generated.collections.queue

import net.egork.generated.collections.IntCollection
import net.egork.generated.collections.IntStream
import net.egork.generated.collections.iterator.IntIterator

class IntArrayQueue(capacity: Int) : IntQueue {
    private var data = IntArray(capacity.takeHighestOneBit() shl 1)
    private var from = 0
    private var to = 0

    constructor() : this(3)

    constructor(array: IntArray) : this(array.size) {
        to = array.size
        System.arraycopy(array, 0, data, 0, to)
    }

    constructor(s: IntStream) : this() {
        addAll(s)
    }

    constructor(c: IntCollection) : this(c.size) {
        addAll(c)
    }

    override val size: Int
        get() = (to - from) and (data.size - 1)

    override fun add(value: Int) {
        ensureCapacity(size + 1)
        data[to++] = value
        to = to and (data.size - 1)
    }

    override fun poll(): Int {
        if (from == to) {
            throw NoSuchElementException()
        }
        val result = data[from++]
        from = from and (data.size - 1)
        return result
    }

    override fun peek(): Int {
        if (from == to) {
            throw NoSuchElementException()
        }
        return data[from]
    }

    override fun intIterator(): IntIterator {
        return object : IntIterator {
            private var at = from

            override val value: Int
                get() {
                    if (at == to) {
                        throw NoSuchElementException()
                    }
                    return data[at]
                }

            override fun advance(): Boolean {
                if (!isValid) {
                    throw NoSuchElementException()
                }
                at++
                at = at and (data.size - 1)
                return isValid
            }

            override val isValid: Boolean
                get() = at != to

            override fun remove() {
                throw UnsupportedOperationException()
            }
        }
    }

    private fun ensureCapacity(capacity: Int) {
        if (data.size <= capacity) {
            val newData = IntArray(capacity.takeHighestOneBit() shl 1)
            if (from <= to) {
                System.arraycopy(data, from, newData, 0, size)
            } else {
                System.arraycopy(data, from, newData, 0, data.size - from)
                System.arraycopy(data, 0, newData, data.size - from, to)
            }
            to = size
            from = 0
            data = newData
        }
    }
}
