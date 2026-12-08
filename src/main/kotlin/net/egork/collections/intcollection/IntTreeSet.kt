package net.egork.collections.intcollection

import net.egork.generated.collections.IntAbstractStream
import net.egork.generated.collections.IntStream
import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.list.IntArrayList
import net.egork.generated.collections.list.IntArrayWrapper
import net.egork.generated.collections.list.LongArrayList
import net.egork.generated.collections.set.IntSet
import java.util.Random

class IntTreeSet(private val comparator: IntComparator) : IntAbstractStream(), IntSet {
    private var root = 0
    private val value = IntArrayList()
    private val left = IntArrayList()
    private val right = IntArrayList()
    private val subtreeSize = IntArrayList()
    private val key = LongArrayList()
    private val random = Random()
    private var leftSplit = 0
    private var rightSplit = 0

    init {
        value.add(0)
        left.add(0)
        right.add(0)
        subtreeSize.add(0)
        key.add(Long.MIN_VALUE)
    }

    constructor() : this(IntComparator.DEFAULT)

    constructor(stream: IntStream) : this(stream, IntComparator.DEFAULT)

    constructor(stream: IntStream, comparator: IntComparator) : this(comparator) {
        addAll(stream)
    }

    constructor(array: IntArray) : this(array, IntComparator.DEFAULT)

    constructor(array: IntArray, comparator: IntComparator) : this(comparator) {
        addAll(IntArrayWrapper(array))
    }

    override val size: Int
        get() = getSize(root)

    private fun getSize(root: Int): Int {
        return subtreeSize.get(root)
    }

    override fun intIterator(): IntIterator {
        return compute().intIterator()
    }

    override fun contains(value: Int): Boolean {
        return has(root, value)
    }

    private fun has(root: Int, v: Int): Boolean {
        if (root == 0) {
            return false
        }
        val compare = comparator.compare(value.get(root), v)
        if (compare == 0) {
            return true
        } else if (compare > 0) {
            return has(left.get(root), v)
        } else {
            return has(right.get(root), v)
        }
    }

    override fun add(value: Int) {
        if (contains(value)) {
            return
        }
        this.value.add(value)
        left.add(0)
        right.add(0)
        subtreeSize.add(1)
        key.add(random.nextLong())
        split(root, value, false)
        root = join(leftSplit, this.value.size - 1)
        root = join(root, rightSplit)
    }

    private fun split(root: Int, v: Int, equalToLeft: Boolean) {
        if (root == 0) {
            leftSplit = 0
            rightSplit = 0
            return
        }
        val compare = comparator.compare(value.get(root), v)
        if (compare > 0 || compare == 0 && !equalToLeft) {
            split(left.get(root), v, equalToLeft)
            left.set(root, rightSplit)
            rightSplit = root
        } else {
            split(right.get(root), v, equalToLeft)
            right.set(root, leftSplit)
            leftSplit = root
        }
        updateSize(root)
    }

    private fun join(lRoot: Int, rRoot: Int): Int {
        if (lRoot == 0) {
            return rRoot
        }
        if (rRoot == 0) {
            return lRoot
        }
        if (key.get(lRoot) > key.get(rRoot)) {
            right.set(lRoot, join(right.get(lRoot), rRoot))
            updateSize(lRoot)
            return lRoot
        } else {
            left.set(rRoot, join(lRoot, left.get(rRoot)))
            updateSize(rRoot)
            return rRoot
        }
    }

    private fun updateSize(root: Int) {
        subtreeSize.set(root, getSize(left.get(root)) + getSize(right.get(root)) + 1)
    }

    fun subSet(fromVal: Int, fromIncl: Boolean, toVal: Int, toIncl: Boolean): IntSet {
        return SubTree(fromVal, fromIncl, toVal, toIncl)
    }

    private inner class SubTree(
        private val fromVal: Int,
        private val fromIncl: Boolean,
        private val toVal: Int,
        private val toIncl: Boolean
    ) : IntAbstractStream(), IntSet {
        private var leftRoot = 0
        private var centerRoot = 0
        private var rightRoot = 0

        override val size: Int
            get() {
                prepare()
                val result = getSize(centerRoot)
                rejoin()
                return result
            }

        private fun rejoin() {
            root = this@IntTreeSet.join(leftRoot, this@IntTreeSet.join(centerRoot, rightRoot))
        }

        private fun prepare() {
            split(root, fromVal, !fromIncl)
            leftRoot = leftSplit
            split(rightSplit, toVal, toIncl)
            centerRoot = leftSplit
            rightRoot = rightSplit
        }

        override fun add(value: Int) {
            throw UnsupportedOperationException()
        }

        override fun intIterator(): IntIterator {
            return compute().intIterator()
        }

        override fun contains(value: Int): Boolean {
            prepare()
            val result = has(centerRoot, value)
            rejoin()
            return result
        }
    }
}
