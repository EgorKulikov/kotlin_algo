package net.egork.collections.intcollection

import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.queue.IntQueue

class Heap(capacity: Int, private var comparator: IntComparator, maxElement: Int) : IntQueue {
    private var elements = IntArray(capacity)
    private val at = IntArray(maxElement)

    constructor(maxElement: Int) : this(10, maxElement)

    constructor(comparator: IntComparator, maxElement: Int) : this(10, comparator, maxElement)

    constructor(capacity: Int, maxElement: Int) : this(capacity, IntComparator.DEFAULT, maxElement)

    init {
        at.fill(-1)
    }

    override var size = 0
        private set

    fun setComparator(comparator: IntComparator) {
        this.comparator = comparator
    }

    override val isEmpty: Boolean
        get() = size == 0

    override fun add(element: Int) {
        ensureCapacity(size + 1)
        elements[size] = element
        at[element] = size
        shiftUp(size++)
    }

    fun shiftUp(index: Int) {
        var i = index
        val elements = this.elements
        val at = this.at
        val comparator = this.comparator
        val value = elements[i]
        while (i != 0) {
            val parent = (i - 1) ushr 1
            val parentValue = elements[parent]
            if (comparator.compare(parentValue, value) <= 0) {
                elements[i] = value
                at[value] = i
                return
            }
            elements[i] = parentValue
            at[parentValue] = i
            i = parent
        }
        elements[0] = value
        at[value] = 0
    }

    fun shiftDown(index: Int) {
        var i = index
        if (i < 0 || i >= size) {
            throw IllegalArgumentException()
        }
        val elements = this.elements
        val comparator = this.comparator
        while (true) {
            var child = (i shl 1) + 1
            if (child >= size) {
                return
            }
            if (child + 1 < size && comparator.compare(elements[child], elements[child + 1]) > 0) {
                child++
            }
            if (comparator.compare(elements[i], elements[child]) <= 0) {
                return
            }
            swap(i, child)
            i = child
        }
    }

    fun getIndex(element: Int): Int {
        return at[element]
    }

    private fun swap(first: Int, second: Int) {
        val temp = elements[first]
        elements[first] = elements[second]
        elements[second] = temp
        at[elements[first]] = first
        at[elements[second]] = second
    }

    private fun ensureCapacity(size: Int) {
        if (elements.size < size) {
            val oldElements = elements
            elements = IntArray(maxOf(2 * elements.size, size))
            System.arraycopy(oldElements, 0, elements, 0, this.size)
        }
    }

    override fun peek(): Int {
        if (isEmpty) {
            throw IndexOutOfBoundsException()
        }
        return elements[0]
    }

    override fun poll(): Int {
        if (isEmpty) {
            throw IndexOutOfBoundsException()
        }
        val result = elements[0]
        at[result] = -1
        if (size == 1) {
            size = 0
            return result
        }
        elements[0] = elements[--size]
        at[elements[0]] = 0
        shiftDown(0)
        return result
    }

    override fun remove(element: Int): Boolean {
        val index = getIndex(element)
        if (index == -1) {
            return false
        }
        val result = elements[index]
        at[result] = -1
        if (index == size - 1) {
            size--
            return true
        }
        elements[index] = elements[--size]
        at[elements[index]] = index
        shiftDown(index)
        shiftUp(index)
        return true
    }

    fun clear() {
        size = 0
        at.fill(-1)
    }

    override fun intIterator(): IntIterator {
        return object : IntIterator {
            private var at = 0

            override val value: Int
                get() = elements[at]

            override fun advance(): Boolean {
                return ++at < size
            }

            override val isValid: Boolean
                get() = at < size

            override fun remove() {
                throw UnsupportedOperationException()
            }
        }
    }
}
