package net.egork.collections.intcollection

import net.egork.generated.collections.IntAbstractStream
import net.egork.generated.collections.list.IntList
import net.egork.generated.collections.pair.IntIntPair
import java.util.Random

class IntTreapArray : IntAbstractStream, IntList {
    private var left: IntArray
    private var right: IntArray
    private var priority: LongArray
    private var value: IntArray
    private var subtreeSize: IntArray
    private var count = 0
    private val random = Random(239)
    private var root = -1
    private var last = 0

    constructor() : super() {
        left = IntArray(10)
        right = IntArray(10)
        priority = LongArray(10)
        value = IntArray(10)
        subtreeSize = IntArray(10)
    }

    constructor(array: IntArray) : super() {
        left = IntArray(array.size)
        right = IntArray(array.size)
        priority = LongArray(array.size)
        value = IntArray(array.size)
        subtreeSize = IntArray(array.size)
        for (i in array.indices) {
            add(array[i])
        }
    }

    override fun get(at: Int): Int {
        var index = at
        if (index < 0 || index >= count) {
            throw IndexOutOfBoundsException()
        }
        var current = root
        while (true) {
            val leftSize = size(left[current])
            if (leftSize == index) {
                return value[current]
            }
            if (leftSize > index) {
                current = left[current]
            } else {
                index -= leftSize + 1
                current = right[current]
            }
        }
    }

    override fun set(at: Int, value: Int) {
        var index = at
        if (index < 0 || index >= count) {
            throw IndexOutOfBoundsException()
        }
        var current = root
        while (true) {
            val leftSize = size(left[current])
            if (leftSize == index) {
                this.value[current] = value
                return
            }
            if (leftSize > index) {
                current = left[current]
            } else {
                index -= leftSize + 1
                current = right[current]
            }
        }
    }

    override fun removeAt(at: Int) {
        root = remove(root, at)
        count--
    }

    private fun remove(root: Int, at: Int): Int {
        val leftSize = size(left[root])
        if (leftSize == at) {
            return merge(left[root], right[root])
        }
        if (leftSize > at) {
            left[root] = remove(left[root], at)
        } else {
            right[root] = remove(right[root], at - leftSize - 1)
        }
        updateSize(root)
        return root
    }

    private fun updateSize(root: Int) {
        subtreeSize[root] = size(left[root]) + size(right[root]) + 1
    }

    private fun merge(cLeft: Int, cRight: Int): Int {
        if (cLeft == -1) {
            return cRight
        }
        if (cRight == -1) {
            return cLeft
        }
        if (priority[cLeft] > priority[cRight]) {
            right[cLeft] = merge(right[cLeft], cRight)
            updateSize(cLeft)
            return cLeft
        } else {
            left[cRight] = merge(cLeft, left[cRight])
            updateSize(cRight)
            return cRight
        }
    }

    fun putBack(from: Int, to: Int) {
        val first = split(root, to + 1, 0)
        val second = split(first.first, from, 0)
        val right = merge(second.first, first.second)
        root = merge(second.second, right)
    }

    override fun addAt(at: Int, value: Int) {
        ensureCapacity(last + 1)
        this.value[last] = value
        priority[last] = random.nextLong()
        left[last] = -1
        right[last] = -1
        subtreeSize[last] = 1
        val result = split(root, at, 0)
        root = merge(result.first, last)
        root = merge(root, result.second)
        count++
        last++
    }

    private fun split(root: Int, key: Int, toAdd: Int): IntIntPair {
        if (root == -1) {
            return IntIntPair(-1, -1)
        }
        val curKey = toAdd + size(left[root])
        if (key <= curKey) {
            val result = split(left[root], key, toAdd)
            left[root] = result.second
            updateSize(root)
            return IntIntPair(result.first, root)
        } else {
            val result = split(right[root], key, curKey + 1)
            right[root] = result.first
            updateSize(root)
            return IntIntPair(root, result.second)
        }
    }

    private fun size(index: Int): Int {
        if (index == -1) {
            return 0
        }
        return subtreeSize[index]
    }

    private fun ensureCapacity(newSize: Int) {
        if (left.size < newSize) {
            val capacity = maxOf(newSize, 2 * count)
            left = left.copyOf(capacity)
            right = right.copyOf(capacity)
            value = value.copyOf(capacity)
            priority = priority.copyOf(capacity)
            subtreeSize = subtreeSize.copyOf(capacity)
        }
    }

    override val size: Int
        get() = count
}
