package net.egork.generated.collections.list

import net.egork.generated.collections.LongReversableCollection
import net.egork.generated.collections.comparator.LongComparator
import net.egork.generated.collections.function.IntToLongFunction
import net.egork.generated.collections.function.LongCharPredicate
import net.egork.generated.collections.function.LongDoublePredicate
import net.egork.generated.collections.function.LongFilter
import net.egork.generated.collections.function.LongIntPredicate
import net.egork.generated.collections.function.LongLongPredicate
import net.egork.generated.collections.iterator.LongIterator

interface LongList : LongReversableCollection {
    companion object {
        val EMPTY: LongList = LongArrayWrapper(LongArray(0))
    }

    //abstract
    operator fun get(index: Int): Long

    operator fun set(index: Int, value: Long)

    fun addAt(index: Int, value: Long)

    fun removeAt(index: Int)

    //base
    override fun first(): Long = get(0)

    override fun last(): Long = get(size - 1)

    fun swap(first: Int, second: Int) {
        if (first == second) {
            return
        }
        val temp = get(first)
        set(first, get(second))
        set(second, temp)
    }

    override fun longIterator(): LongIterator {
        return object : LongIterator {
            private var at = 0
            private var removed = false

            override val value: Long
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

    override fun reverseIterator(): LongIterator {
        return object : LongIterator {
            private var at = size - 1
            private var removed = false

            override val value: Long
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

    override fun add(value: Long) {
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
        var result = Long.MAX_VALUE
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

    fun minIndex(comparator: LongComparator): Int {
        var result = Long.MIN_VALUE
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == Long.MIN_VALUE || comparator.compare(result, current) > 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun maxIndex(): Int {
        var result = Long.MIN_VALUE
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

    fun maxIndex(comparator: LongComparator): Int {
        var result = Long.MIN_VALUE
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == Long.MIN_VALUE || comparator.compare(result, current) < 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun sort(): LongList {
        sort(LongComparator.DEFAULT)
        return this
    }

    fun sort(comparator: LongComparator): LongList {
        sort(this, comparator)
        return this
    }

    fun find(value: Long): Int {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun find(filter: LongFilter): Int {
        val size = this.size
        for (i in 0 until size) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun findLast(value: Long): Int {
        for (i in size - 1 downTo 0) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun findLast(filter: LongFilter): Int {
        for (i in size - 1 downTo 0) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun nextPermutation(): Boolean = nextPermutation(LongComparator.DEFAULT)

    fun nextPermutation(comparator: LongComparator): Boolean {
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

    fun unique(): LongList {
        var last = Long.MIN_VALUE
        val result: LongList = LongArrayList()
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

    fun mismatch(l: LongList): Int {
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

    fun mismatch(l: DoubleList, p: LongDoublePredicate): Int {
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

    fun mismatch(l: IntList, p: LongIntPredicate): Int {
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

    fun mismatch(l: LongList, p: LongLongPredicate): Int {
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

    fun mismatch(l: CharList, p: LongCharPredicate): Int {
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
    fun fill(value: Long): LongList {
        val size = this.size
        for (i in 0 until size) {
            set(i, value)
        }
        return this
    }

    fun fill(f: IntToLongFunction): LongList {
        val size = this.size
        for (i in 0 until size) {
            set(i, f.value(i))
        }
        return this
    }

    fun replace(sample: Long, value: Long): LongList {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == sample) {
                set(i, value)
            }
        }
        return this
    }

    fun replace(f: LongFilter, value: Long): LongList {
        val size = this.size
        for (i in 0 until size) {
            if (f.accept(get(i))) {
                set(i, value)
            }
        }
        return this
    }

    fun binarySearch(f: LongFilter): Int {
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

    fun moreOrEqual(value: Long): Int {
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

    fun moreOrEqual(value: Long, c: LongComparator): Int {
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

    fun more(value: Long): Int {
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

    fun more(value: Long, c: LongComparator): Int {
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
    fun subList(from: Int, to: Int): LongList {
        val self = this
        if (from < 0 || from > to || to > size) {
            throw IndexOutOfBoundsException("from = " + from + ", to = " + to + ", size = " + size)
        }
        return object : LongList {
            private val shift = from
            private val length = to - from

            override val size: Int
                get() = length

            override fun get(index: Int): Long {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                return self.get(index + shift)
            }

            override fun addAt(index: Int, value: Long) {
                throw UnsupportedOperationException()
            }

            override fun removeAt(index: Int) {
                throw UnsupportedOperationException()
            }

            override fun set(index: Int, value: Long) {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                self.set(index + shift, value)
            }

            override fun compute(): LongList = LongArrayList(this)
        }
    }
}
