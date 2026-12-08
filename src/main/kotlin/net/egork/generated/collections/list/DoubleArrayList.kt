package net.egork.generated.collections.list

import net.egork.generated.collections.DoubleAbstractStream
import net.egork.generated.collections.DoubleCollection
import net.egork.generated.collections.DoubleStream

class DoubleArrayList private constructor(private var data: DoubleArray, size: Int) : DoubleAbstractStream(), DoubleList {
    constructor() : this(3)

    constructor(capacity: Int) : this(DoubleArray(capacity), 0)

    constructor(c: DoubleCollection) : this(c.size) {
        addAll(c)
    }

    constructor(c: DoubleStream) : this() {
        if (c is DoubleCollection) {
            ensureCapacity(c.size)
        }
        addAll(c)
    }

    constructor(c: DoubleArrayList) : this(c.data.clone(), c.size)

    constructor(arr: DoubleArray) : this(arr.clone(), arr.size)

    override var size: Int = size
        private set

    override fun get(index: Int): Double {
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

    override fun addAt(index: Int, value: Double) {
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

    override fun set(index: Int, value: Double) {
        if (index >= size) {
            throw IndexOutOfBoundsException("at = " + index + ", size = " + size)
        }
        data[index] = value
    }
}
