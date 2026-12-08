package net.egork.generated.collections.queue

import net.egork.generated.collections.LongCollection
import net.egork.generated.collections.LongStream
import net.egork.generated.collections.iterator.LongIterator

class LongArrayQueue(capacity: Int) : LongQueue {
    private var data = LongArray(capacity.takeHighestOneBit() shl 1)
    private var from = 0
    private var to = 0

    constructor() : this(3)

    constructor(array: LongArray) : this(array.size) {
        to = array.size
        System.arraycopy(array, 0, data, 0, to)
    }

    constructor(s: LongStream) : this() {
        addAll(s)
    }

    constructor(c: LongCollection) : this(c.size) {
        addAll(c)
    }

    override val size: Int
        get() = (to - from) and (data.size - 1)

    override fun add(value: Long) {
        ensureCapacity(size + 1)
        data[to++] = value
        to = to and (data.size - 1)
    }

    override fun poll(): Long {
        if (from == to) {
            throw NoSuchElementException()
        }
        val result = data[from++]
        from = from and (data.size - 1)
        return result
    }

    override fun peek(): Long {
        if (from == to) {
            throw NoSuchElementException()
        }
        return data[from]
    }

    override fun longIterator(): LongIterator {
        return object : LongIterator {
            private var at = from

            override val value: Long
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
            val newData = LongArray(capacity.takeHighestOneBit() shl 1)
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
