package net.egork.generated.collections.list

import net.egork.generated.collections.IntAbstractStream
import net.egork.generated.collections.IntCollection
import net.egork.generated.collections.IntStream

class IntArrayList private constructor(private var data: IntArray, size: Int) : IntAbstractStream(), IntList {
    constructor() : this(3)

    constructor(capacity: Int) : this(IntArray(capacity), 0)

    constructor(c: IntCollection) : this(c.size) {
        addAll(c)
    }

    constructor(c: IntStream) : this() {
        if (c is IntCollection) {
            ensureCapacity(c.size)
        }
        addAll(c)
    }

    constructor(c: IntArrayList) : this(c.data.clone(), c.size)

    constructor(arr: IntArray) : this(arr.clone(), arr.size)

    override var size: Int = size
        private set

    override fun get(index: Int): Int {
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

    override fun addAt(index: Int, value: Int) {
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

    override fun set(index: Int, value: Int) {
        if (index >= size) {
            throw IndexOutOfBoundsException("at = " + index + ", size = " + size)
        }
        data[index] = value
    }

    override fun toArray(): IntArray = data.copyOf(size)
}
