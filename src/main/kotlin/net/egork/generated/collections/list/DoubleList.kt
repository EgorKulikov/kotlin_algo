package net.egork.generated.collections.list

import net.egork.generated.collections.DoubleReversableCollection
import net.egork.generated.collections.comparator.DoubleComparator
import net.egork.generated.collections.function.DoubleCharPredicate
import net.egork.generated.collections.function.DoubleDoublePredicate
import net.egork.generated.collections.function.DoubleFilter
import net.egork.generated.collections.function.DoubleIntPredicate
import net.egork.generated.collections.function.DoubleLongPredicate
import net.egork.generated.collections.function.IntToDoubleFunction
import net.egork.generated.collections.iterator.DoubleIterator

interface DoubleList : DoubleReversableCollection {
    companion object {
        val EMPTY: DoubleList = DoubleArrayWrapper(DoubleArray(0))
    }

    //abstract
    operator fun get(index: Int): Double

    operator fun set(index: Int, value: Double)

    fun addAt(index: Int, value: Double)

    fun removeAt(index: Int)

    //base
    override fun first(): Double = get(0)

    override fun last(): Double = get(size - 1)

    fun swap(first: Int, second: Int) {
        if (first == second) {
            return
        }
        val temp = get(first)
        set(first, get(second))
        set(second, temp)
    }

    override fun doubleIterator(): DoubleIterator {
        return object : DoubleIterator {
            private var at = 0
            private var removed = false

            override val value: Double
                get() {
                    if (removed) {
                        throw IllegalStateException()
                    }
                    return get(at)
                }

            override fun advance(): Boolean {
                at++
                removed = false
                return isValid
            }

            override val isValid: Boolean
                get() = !removed && at < size

            override fun remove() {
                removeAt(at)
                at--
                removed = true
            }
        }
    }

    override fun reverseIterator(): DoubleIterator {
        return object : DoubleIterator {
            private var at = size - 1
            private var removed = false

            override val value: Double
                get() {
                    if (removed) {
                        throw IllegalStateException()
                    }
                    return get(at)
                }

            override fun advance(): Boolean {
                at--
                removed = false
                return isValid
            }

            override val isValid: Boolean
                get() = !removed && at >= 0

            override fun remove() {
                removeAt(at)
                removed = true
            }
        }
    }

    override fun add(value: Double) {
        addAt(size, value)
    }

    fun popLast() {
        removeAt(size - 1)
    }

    fun popFirst() {
        removeAt(0)
    }

    //algorithms
    fun minIndex(): Int {
        var result = Double.POSITIVE_INFINITY
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (current < result) {
                result = current
                at = i
            }
        }
        return at
    }

    fun minIndex(comparator: DoubleComparator): Int {
        var result = java.lang.Double.MIN_NORMAL
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == java.lang.Double.MIN_NORMAL || comparator.compare(result, current) > 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun maxIndex(): Int {
        var result = Double.NEGATIVE_INFINITY
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (current > result) {
                result = current
                at = i
            }
        }
        return at
    }

    fun maxIndex(comparator: DoubleComparator): Int {
        var result = java.lang.Double.MIN_NORMAL
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == java.lang.Double.MIN_NORMAL || comparator.compare(result, current) < 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun sort(): DoubleList {
        sort(DoubleComparator.DEFAULT)
        return this
    }

    fun sort(comparator: DoubleComparator): DoubleList {
        sort(this, comparator)
        return this
    }

    fun find(value: Double): Int {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun find(filter: DoubleFilter): Int {
        val size = this.size
        for (i in 0 until size) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun findLast(value: Double): Int {
        for (i in size - 1 downTo 0) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun findLast(filter: DoubleFilter): Int {
        for (i in size - 1 downTo 0) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun nextPermutation(): Boolean = nextPermutation(DoubleComparator.DEFAULT)

    fun nextPermutation(comparator: DoubleComparator): Boolean {
        val size = this.size
        var last = get(size - 1)
        for (i in size - 2 downTo 0) {
            val current = get(i)
            if (comparator.compare(last, current) > 0) {
                for (j in size - 1 downTo i + 1) {
                    if (comparator.compare(get(j), current) > 0) {
                        swap(i, j)
                        subList(i + 1, size).inPlaceReverse()
                        return true
                    }
                }
            }
            last = current
        }
        return false
    }

    fun inPlaceReverse() {
        var i = 0
        var j = size - 1
        while (i < j) {
            swap(i, j)
            i++
            j--
        }
    }

    fun unique(): DoubleList {
        var last = java.lang.Double.MIN_NORMAL
        val result: DoubleList = DoubleArrayList()
        val size = this.size
        for (i in 0 until size) {
            val current = get(i)
            if (current != last) {
                result.add(current)
                last = current
            }
        }
        return result
    }

    fun mismatch(l: DoubleList): Int {
        val size = minOf(size, l.size)
        for (i in 0 until size) {
            if (get(i) != l.get(i)) {
                return i
            }
        }
        if (size != l.size) {
            return size
        }
        return -1
    }

    fun mismatch(l: DoubleList, p: DoubleDoublePredicate): Int {
        val size = minOf(size, l.size)
        for (i in 0 until size) {
            if (!p.value(get(i), l.get(i))) {
                return i
            }
        }
        if (size != l.size) {
            return size
        }
        return -1
    }

    fun mismatch(l: IntList, p: DoubleIntPredicate): Int {
        val size = minOf(size, l.size)
        for (i in 0 until size) {
            if (!p.value(get(i), l.get(i))) {
                return i
            }
        }
        if (size != l.size) {
            return size
        }
        return -1
    }

    fun mismatch(l: LongList, p: DoubleLongPredicate): Int {
        val size = minOf(size, l.size)
        for (i in 0 until size) {
            if (!p.value(get(i), l.get(i))) {
                return i
            }
        }
        if (size != l.size) {
            return size
        }
        return -1
    }

    fun mismatch(l: CharList, p: DoubleCharPredicate): Int {
        val size = minOf(size, l.size)
        for (i in 0 until size) {
            if (!p.value(get(i), l.get(i))) {
                return i
            }
        }
        if (size != l.size) {
            return size
        }
        return -1
    }
    fun fill(value: Double): DoubleList {
        val size = this.size
        for (i in 0 until size) {
            set(i, value)
        }
        return this
    }

    fun fill(f: IntToDoubleFunction): DoubleList {
        val size = this.size
        for (i in 0 until size) {
            set(i, f.value(i))
        }
        return this
    }

    fun replace(sample: Double, value: Double): DoubleList {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == sample) {
                set(i, value)
            }
        }
        return this
    }

    fun replace(f: DoubleFilter, value: Double): DoubleList {
        val size = this.size
        for (i in 0 until size) {
            if (f.accept(get(i))) {
                set(i, value)
            }
        }
        return this
    }

    fun binarySearch(f: DoubleFilter): Int {
        var left = 0
        var right = size
        while (left < right) {
            val middle = (left + right) shr 1
            if (f.accept(get(middle))) {
                right = middle
            } else {
                left = middle + 1
            }
        }
        return left
    }

    fun moreOrEqual(value: Double): Int {
        var left = 0
        var right = size
        while (left < right) {
            val middle = (left + right) shr 1
            if (value <= get(middle)) {
                right = middle
            } else {
                left = middle + 1
            }
        }
        return left
    }

    fun moreOrEqual(value: Double, c: DoubleComparator): Int {
        var left = 0
        var right = size
        while (left < right) {
            val middle = (left + right) shr 1
            if (c.compare(value, get(middle)) <= 0) {
                right = middle
            } else {
                left = middle + 1
            }
        }
        return left
    }

    fun more(value: Double): Int {
        var left = 0
        var right = size
        while (left < right) {
            val middle = (left + right) shr 1
            if (value < get(middle)) {
                right = middle
            } else {
                left = middle + 1
            }
        }
        return left
    }

    fun more(value: Double, c: DoubleComparator): Int {
        var left = 0
        var right = size
        while (left < right) {
            val middle = (left + right) shr 1
            if (c.compare(value, get(middle)) < 0) {
                right = middle
            } else {
                left = middle + 1
            }
        }
        return left
    }

    //views
    fun subList(from: Int, to: Int): DoubleList {
        val self = this
        if (from < 0 || from > to || to > size) {
            throw IndexOutOfBoundsException("from = " + from + ", to = " + to + ", size = " + size)
        }
        return object : DoubleList {
            private val shift = from
            private val length = to - from

            override val size: Int
                get() = length

            override fun get(index: Int): Double {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                return self.get(index + shift)
            }

            override fun addAt(index: Int, value: Double) {
                throw UnsupportedOperationException()
            }

            override fun removeAt(index: Int) {
                throw UnsupportedOperationException()
            }

            override fun set(index: Int, value: Double) {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                self.set(index + shift, value)
            }

            override fun compute(): DoubleList = DoubleArrayList(this)
        }
    }
}
