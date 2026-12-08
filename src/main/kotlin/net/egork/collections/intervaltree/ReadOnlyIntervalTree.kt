package net.egork.collections.intervaltree

abstract class ReadOnlyIntervalTree protected constructor(protected var array: LongArray) :
    IntervalTree(array.size, false) {
    // assigned in initData, which the base constructor calls
    protected lateinit var value: LongArray

    init {
        this.init()
    }

    override fun initData(size: Int, nodeCount: Int) {
        value = LongArray(nodeCount)
    }

    override fun initAfter(root: Int, left: Int, right: Int, middle: Int) {
        value[root] = joinValue(value[2 * root + 1], value[2 * root + 2])
    }

    override fun initBefore(root: Int, left: Int, right: Int, middle: Int) {
    }

    override fun initLeaf(root: Int, index: Int) {
        value[root] = array[index]
    }

    override fun updatePostProcess(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long, middle: Int) {
        throw UnsupportedOperationException()
    }

    override fun updatePreProcess(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long, middle: Int) {
        throw UnsupportedOperationException()
    }

    override fun updateFull(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long) {
        throw UnsupportedOperationException()
    }

    override fun queryPostProcess(
        root: Int, left: Int, right: Int, from: Int, to: Int, middle: Int, leftResult: Long, rightResult: Long
    ): Long {
        return joinValue(leftResult, rightResult)
    }

    override fun queryPreProcess(root: Int, left: Int, right: Int, from: Int, to: Int, middle: Int) {
    }

    override fun queryFull(root: Int, left: Int, right: Int, from: Int, to: Int): Long {
        return value[root]
    }

    override fun emptySegmentResult(): Long {
        return neutralValue()
    }

    override fun update(from: Int, to: Int, delta: Long) {
        throw UnsupportedOperationException()
    }

    override fun update(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long) {
        throw UnsupportedOperationException()
    }

    protected abstract fun neutralValue(): Long

    protected abstract fun joinValue(left: Long, right: Long): Long
}
