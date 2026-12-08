package net.egork.generated.collections.list

import net.egork.generated.collections.DoubleAbstractStream

class DoubleArrayWrapper(private val data: DoubleArray) : DoubleAbstractStream(), DoubleList {
    override val size: Int
        get() = data.size

    override fun get(index: Int): Double = data[index]

    override fun addAt(index: Int, value: Double) {
        throw UnsupportedOperationException()
    }

    override fun removeAt(index: Int) {
        throw UnsupportedOperationException()
    }

    override fun set(index: Int, value: Double) {
        data[index] = value
    }
}
