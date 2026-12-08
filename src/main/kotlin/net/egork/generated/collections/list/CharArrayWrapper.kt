package net.egork.generated.collections.list

import net.egork.generated.collections.CharAbstractStream

class CharArrayWrapper(private val data: CharArray) : CharAbstractStream(), CharList {
    override val size: Int
        get() = data.size

    override fun get(index: Int): Char = data[index]

    override fun addAt(index: Int, value: Char) {
        throw UnsupportedOperationException()
    }

    override fun removeAt(index: Int) {
        throw UnsupportedOperationException()
    }

    override fun set(index: Int, value: Char) {
        data[index] = value
    }
}
