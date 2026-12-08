package net.egork.collections.intervaltree

class SumIntervalTree : LongIntervalTree {
    // still null while the base constructor runs init() for the size-only constructor
    private val array: LongArray?

    constructor(size: Int) : super(size) {
        array = null
    }

    constructor(array: LongArray) : super(array.size, false) {
        this.array = array
        this.init()
    }

    override fun initValue(index: Int): Long {
        val array = this.array ?: return 0
        return array[index]
    }

    override fun joinValue(left: Long, right: Long): Long {
        return left + right
    }

    override fun joinDelta(was: Long, delta: Long): Long {
        return was + delta
    }

    override fun accumulate(value: Long, delta: Long, length: Int): Long {
        return value + delta * length
    }

    override fun neutralValue(): Long {
        return 0
    }

    override fun neutralDelta(): Long {
        return 0
    }
}
