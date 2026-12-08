package net.egork.generated.collections.list

import net.egork.generated.collections.LongAbstractStream

class LongArrayWrapper(private val data: LongArray) : LongAbstractStream(), LongList {
    override val size: Int
        get() = data.size

    override fun get(index: Int): Long = data[index]

    override fun addAt(index: Int, value: Long) {
        throw UnsupportedOperationException()
    }

    override fun removeAt(index: Int) {
        throw UnsupportedOperationException()
    }

    override fun set(index: Int, value: Long) {
        data[index] = value
    }
}
