package net.egork.generated.collections.list

import net.egork.generated.collections.IntReversableCollection
import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.function.IntCharPredicate
import net.egork.generated.collections.function.IntDoublePredicate
import net.egork.generated.collections.function.IntFilter
import net.egork.generated.collections.function.IntIntPredicate
import net.egork.generated.collections.function.IntLongPredicate
import net.egork.generated.collections.function.IntToIntFunction
import net.egork.generated.collections.iterator.IntIterator

interface IntList : IntReversableCollection {
    companion object {
        val EMPTY: IntList = IntArrayWrapper(IntArray(0))
    }

    //abstract
    operator fun get(index: Int): Int

    operator fun set(index: Int, value: Int)

    fun addAt(index: Int, value: Int)

    fun removeAt(index: Int)

    //base
    override fun first(): Int = get(0)

    override fun last(): Int = get(size - 1)

    fun swap(first: Int, second: Int) {
        if (first == second) {
            return
        }
        val temp = get(first)
        set(first, get(second))
        set(second, temp)
    }

    override fun intIterator(): IntIterator {
        return object : IntIterator {
            private var at = 0
            private var removed = false

            override val value: Int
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

    override fun reverseIterator(): IntIterator {
        return object : IntIterator {
            private var at = size - 1
            private var removed = false

            override val value: Int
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

    override fun add(value: Int) {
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
        var result = Int.MAX_VALUE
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

    fun minIndex(comparator: IntComparator): Int {
        var result = Int.MIN_VALUE
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == Int.MIN_VALUE || comparator.compare(result, current) > 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun maxIndex(): Int {
        var result = Int.MIN_VALUE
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

    fun maxIndex(comparator: IntComparator): Int {
        var result = Int.MIN_VALUE
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == Int.MIN_VALUE || comparator.compare(result, current) < 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun sort(): IntList {
        sort(IntComparator.DEFAULT)
        return this
    }

    fun sort(comparator: IntComparator): IntList {
        sort(this, comparator)
        return this
    }

    fun find(value: Int): Int {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun find(filter: IntFilter): Int {
        val size = this.size
        for (i in 0 until size) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun findLast(value: Int): Int {
        for (i in size - 1 downTo 0) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun findLast(filter: IntFilter): Int {
        for (i in size - 1 downTo 0) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun nextPermutation(): Boolean = nextPermutation(IntComparator.DEFAULT)

    fun nextPermutation(comparator: IntComparator): Boolean {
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

    fun unique(): IntList {
        var last = Int.MIN_VALUE
        val result: IntList = IntArrayList()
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

    fun mismatch(l: IntList): Int {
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

    fun mismatch(l: DoubleList, p: IntDoublePredicate): Int {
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

    fun mismatch(l: IntList, p: IntIntPredicate): Int {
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

    fun mismatch(l: LongList, p: IntLongPredicate): Int {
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

    fun mismatch(l: CharList, p: IntCharPredicate): Int {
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
    fun fill(value: Int): IntList {
        val size = this.size
        for (i in 0 until size) {
            set(i, value)
        }
        return this
    }

    fun fill(f: IntToIntFunction): IntList {
        val size = this.size
        for (i in 0 until size) {
            set(i, f.value(i))
        }
        return this
    }

    fun replace(sample: Int, value: Int): IntList {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == sample) {
                set(i, value)
            }
        }
        return this
    }

    fun replace(f: IntFilter, value: Int): IntList {
        val size = this.size
        for (i in 0 until size) {
            if (f.accept(get(i))) {
                set(i, value)
            }
        }
        return this
    }

    fun binarySearch(f: IntFilter): Int {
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

    fun moreOrEqual(value: Int): Int {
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

    fun moreOrEqual(value: Int, c: IntComparator): Int {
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

    fun more(value: Int): Int {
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

    fun more(value: Int, c: IntComparator): Int {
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
    fun subList(from: Int, to: Int): IntList {
        val self = this
        if (from < 0 || from > to || to > size) {
            throw IndexOutOfBoundsException("from = " + from + ", to = " + to + ", size = " + size)
        }
        return object : IntList {
            private val shift = from
            private val length = to - from

            override val size: Int
                get() = length

            override fun get(index: Int): Int {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                return self.get(index + shift)
            }

            override fun addAt(index: Int, value: Int) {
                throw UnsupportedOperationException()
            }

            override fun removeAt(index: Int) {
                throw UnsupportedOperationException()
            }

            override fun set(index: Int, value: Int) {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                self.set(index + shift, value)
            }

            override fun compute(): IntList = IntArrayList(this)
        }
    }
}
