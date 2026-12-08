package net.egork.collections.intervaltree

abstract class IntervalTree(protected var size: Int, shouldInit: Boolean) {
    protected constructor(size: Int) : this(size, true)

    init {
        val nodeCount = maxOf(1, Integer.highestOneBit(size) shl 2)
        initData(size, nodeCount)
        if (shouldInit) {
            this.init()
        }
    }

    protected abstract fun initData(size: Int, nodeCount: Int)

    protected abstract fun initAfter(root: Int, left: Int, right: Int, middle: Int)

    protected abstract fun initBefore(root: Int, left: Int, right: Int, middle: Int)

    protected abstract fun initLeaf(root: Int, index: Int)

    protected abstract fun updatePostProcess(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long, middle: Int)

    protected abstract fun updatePreProcess(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long, middle: Int)

    protected abstract fun updateFull(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long)

    protected abstract fun queryPostProcess(
        root: Int, left: Int, right: Int, from: Int, to: Int, middle: Int, leftResult: Long, rightResult: Long
    ): Long

    protected abstract fun queryPreProcess(root: Int, left: Int, right: Int, from: Int, to: Int, middle: Int)

    protected abstract fun queryFull(root: Int, left: Int, right: Int, from: Int, to: Int): Long

    protected abstract fun emptySegmentResult(): Long

    open fun init() {
        if (size == 0) {
            return
        }
        init(0, 0, size - 1)
    }

    private fun init(root: Int, left: Int, right: Int) {
        if (left == right) {
            initLeaf(root, left)
        } else {
            val middle = (left + right) shr 1
            initBefore(root, left, right, middle)
            init(2 * root + 1, left, middle)
            init(2 * root + 2, middle + 1, right)
            initAfter(root, left, right, middle)
        }
    }

    open fun update(from: Int, to: Int, delta: Long) {
        update(0, 0, size - 1, from, to, delta)
    }

    protected open fun update(root: Int, left: Int, right: Int, from: Int, to: Int, delta: Long) {
        if (left > to || right < from) {
            return
        }
        if (left >= from && right <= to) {
            updateFull(root, left, right, from, to, delta)
            return
        }
        val middle = (left + right) shr 1
        updatePreProcess(root, left, right, from, to, delta, middle)
        update(2 * root + 1, left, middle, from, to, delta)
        update(2 * root + 2, middle + 1, right, from, to, delta)
        updatePostProcess(root, left, right, from, to, delta, middle)
    }

    open fun query(from: Int, to: Int): Long {
        return query(0, 0, size - 1, from, to)
    }

    protected open fun query(root: Int, left: Int, right: Int, from: Int, to: Int): Long {
        if (left > to || right < from) {
            return emptySegmentResult()
        }
        if (left >= from && right <= to) {
            return queryFull(root, left, right, from, to)
        }
        val middle = (left + right) shr 1
        queryPreProcess(root, left, right, from, to, middle)
        val leftResult = query(2 * root + 1, left, middle, from, to)
        val rightResult = query(2 * root + 2, middle + 1, right, from, to)
        return queryPostProcess(root, left, right, from, to, middle, leftResult, rightResult)
    }
}
