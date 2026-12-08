package net.egork.generated.collections.list

import net.egork.generated.collections.IntAbstractStream

class IntArrayWrapper(private val data: IntArray) : IntAbstractStream(), IntList {
    override val size: Int
        get() = data.size

    override fun get(index: Int): Int = data[index]

    override fun addAt(index: Int, value: Int) {
        throw UnsupportedOperationException()
    }

    override fun removeAt(index: Int) {
        throw UnsupportedOperationException()
    }

    override fun set(index: Int, value: Int) {
        data[index] = value
    }
}
