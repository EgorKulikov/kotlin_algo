package net.egork.collections.intervaltree

abstract class LongIntervalTree(size: Int, shouldInit: Boolean) : IntervalTree(size, shouldInit) {
    // assigned in initData, which the base constructor calls
    protected lateinit var value: LongArray
    protected lateinit var delta: LongArray

    protected constructor(size: Int) : this(size, true)

    override fun initData(size: Int, nodeCount: Int) {
        value = LongArray(nodeCount)
        delta = LongArray(nodeCount)
    }

    protected abstract fun joinValue(left: Long, right: Long): Long

    protected abstract fun joinDelta(was: Long, delta: Long): Long

    protected abstract fun accumulate(value: Long, delta: Long, length: Int): Long

    protected abstract fun neutralValue(): Long

    protected abstract fun neutralDelta(): Long

    protected open fun initValue(index: Int): Long {
        return neutralValue()
    }

    override fun initAfter(root: Int, left: Int, right: Int, middle: Int) {
        value[root] = joinValue(value[2 * root + 1], value[2 * root + 2])
        delta[root] = neutralDelta()
    }

    override fun initBefore(root: Int, left: Int, right: Int, middle: Int) {
    }

    override fun initLeaf(root: Int, index: Int) {
        value[root] = initValue(index)
        delta[root] = neutralDelta()
    }

    override fun updatePostProcess(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long, middle: Int) {
        value[root] = joinValue(value[2 * root + 1], value[2 * root + 2])
    }

    override fun updatePreProcess(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long, middle: Int) {
        pushDown(root, left, middle, right)
    }

    protected open fun pushDown(root: Int, left: Int, middle: Int, right: Int) {
        val value = this.value
        val delta = this.delta
        value[2 * root + 1] = accumulate(value[2 * root + 1], delta[root], middle - left + 1)
        value[2 * root + 2] = accumulate(value[2 * root + 2], delta[root], right - middle)
        delta[2 * root + 1] = joinDelta(delta[2 * root + 1], delta[root])
        delta[2 * root + 2] = joinDelta(delta[2 * root + 2], delta[root])
        delta[root] = neutralDelta()
    }

    override fun updateFull(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long) {
        value[root] = accumulate(value[root], delta, right - left + 1)
        this.delta[root] = joinDelta(this.delta[root], delta)
    }

    override fun queryPostProcess(
        root: Int, left: Int, right: Int, from: Int, to: Int, middle: Int, leftResult: Long, rightResult: Long
    ): Long {
        return joinValue(leftResult, rightResult)
    }

    override fun queryPreProcess(root: Int, left: Int, right: Int, from: Int, to: Int, middle: Int) {
        pushDown(root, left, middle, right)
    }

    override fun queryFull(root: Int, left: Int, right: Int, from: Int, to: Int): Long {
        return value[root]
    }

    override fun emptySegmentResult(): Long {
        return neutralValue()
    }
}
