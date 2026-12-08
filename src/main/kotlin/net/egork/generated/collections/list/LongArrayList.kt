package net.egork.generated.collections.list

import net.egork.generated.collections.LongAbstractStream
import net.egork.generated.collections.LongCollection
import net.egork.generated.collections.LongStream

class LongArrayList private constructor(private var data: LongArray, size: Int) : LongAbstractStream(), LongList {
    constructor() : this(3)

    constructor(capacity: Int) : this(LongArray(capacity), 0)

    constructor(c: LongCollection) : this(c.size) {
        addAll(c)
    }

    constructor(c: LongStream) : this() {
        if (c is LongCollection) {
            ensureCapacity(c.size)
        }
        addAll(c)
    }

    constructor(c: LongArrayList) : this(c.data.clone(), c.size)

    constructor(arr: LongArray) : this(arr.clone(), arr.size)

    override var size: Int = size
        private set

    override fun get(index: Int): Long {
        if (index >= size) {
            throw IndexOutOfBoundsException("at = " + index + ", size = " + size)
        }
        return data[index]
    }

    private fun ensureCapacity(capacity: Int) {
        if (data.size >= capacity) {
            return
        }
        data = data.copyOf(maxOf(2 * data.size, capacity))
    }

    override fun addAt(index: Int, value: Long) {
        ensureCapacity(size + 1)
        if (index > size || index < 0) {
            throw IndexOutOfBoundsException("at = " + index + ", size = " + size)
        }
        if (index != size) {
            System.arraycopy(data, index, data, index + 1, size - index)
        }
        data[index] = value
        size++
    }

    override fun removeAt(index: Int) {
        if (index >= size || index < 0) {
            throw IndexOutOfBoundsException("at = " + index + ", size = " + size)
        }
        if (index != size - 1) {
            System.arraycopy(data, index + 1, data, index, size - index - 1)
        }
        size--
    }

    override fun set(index: Int, value: Long) {
        if (index >= size) {
            throw IndexOutOfBoundsException("at = " + index + ", size = " + size)
        }
        data[index] = value
    }
}
