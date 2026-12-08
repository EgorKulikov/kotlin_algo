package net.egork.collections.intervaltree

abstract class ArrayBasedIntervalTree protected constructor(private val array: LongArray) :
    LongIntervalTree(array.size, false) {
    init {
        this.init()
    }

    override fun initValue(index: Int): Long {
        return array[index]
    }
}
