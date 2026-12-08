package net.egork.generated.collections.list

import net.egork.generated.collections.CharReversableCollection
import net.egork.generated.collections.comparator.CharComparator
import net.egork.generated.collections.function.CharCharPredicate
import net.egork.generated.collections.function.CharDoublePredicate
import net.egork.generated.collections.function.CharFilter
import net.egork.generated.collections.function.CharIntPredicate
import net.egork.generated.collections.function.CharLongPredicate
import net.egork.generated.collections.function.IntToCharFunction
import net.egork.generated.collections.iterator.CharIterator

interface CharList : CharReversableCollection {
    companion object {
        val EMPTY: CharList = CharArrayWrapper(CharArray(0))
    }

    //abstract
    operator fun get(index: Int): Char

    operator fun set(index: Int, value: Char)

    fun addAt(index: Int, value: Char)

    fun removeAt(index: Int)

    //base
    override fun first(): Char = get(0)

    override fun last(): Char = get(size - 1)

    fun swap(first: Int, second: Int) {
        if (first == second) {
            return
        }
        val temp = get(first)
        set(first, get(second))
        set(second, temp)
    }

    override fun charIterator(): CharIterator {
        return object : CharIterator {
            private var at = 0
            private var removed = false

            override val value: Char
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

    override fun reverseIterator(): CharIterator {
        return object : CharIterator {
            private var at = size - 1
            private var removed = false

            override val value: Char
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

    override fun add(value: Char) {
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
        var result = Char.MAX_VALUE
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

    fun minIndex(comparator: CharComparator): Int {
        var result = Char.MAX_VALUE
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == Char.MAX_VALUE || comparator.compare(result, current) > 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun maxIndex(): Int {
        var result = Char.MIN_VALUE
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

    fun maxIndex(comparator: CharComparator): Int {
        var result = Char.MAX_VALUE
        val size = this.size
        var at = -1
        for (i in 0 until size) {
            val current = get(i)
            if (result == Char.MAX_VALUE || comparator.compare(result, current) < 0) {
                result = current
                at = i
            }
        }
        return at
    }

    fun sort(): CharList {
        sort(CharComparator.DEFAULT)
        return this
    }

    fun sort(comparator: CharComparator): CharList {
        sort(this, comparator)
        return this
    }

    fun find(value: Char): Int {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun find(filter: CharFilter): Int {
        val size = this.size
        for (i in 0 until size) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun findLast(value: Char): Int {
        for (i in size - 1 downTo 0) {
            if (get(i) == value) {
                return i
            }
        }
        return -1
    }

    fun findLast(filter: CharFilter): Int {
        for (i in size - 1 downTo 0) {
            if (filter.accept(get(i))) {
                return i
            }
        }
        return -1
    }

    fun nextPermutation(): Boolean = nextPermutation(CharComparator.DEFAULT)

    fun nextPermutation(comparator: CharComparator): Boolean {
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

    fun unique(): CharList {
        var last = Char.MAX_VALUE
        val result: CharList = CharArrayList()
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

    fun mismatch(l: CharList): Int {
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

    fun mismatch(l: DoubleList, p: CharDoublePredicate): Int {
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

    fun mismatch(l: IntList, p: CharIntPredicate): Int {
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

    fun mismatch(l: LongList, p: CharLongPredicate): Int {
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

    fun mismatch(l: CharList, p: CharCharPredicate): Int {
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
    fun fill(value: Char): CharList {
        val size = this.size
        for (i in 0 until size) {
            set(i, value)
        }
        return this
    }

    fun fill(f: IntToCharFunction): CharList {
        val size = this.size
        for (i in 0 until size) {
            set(i, f.value(i))
        }
        return this
    }

    fun replace(sample: Char, value: Char): CharList {
        val size = this.size
        for (i in 0 until size) {
            if (get(i) == sample) {
                set(i, value)
            }
        }
        return this
    }

    fun replace(f: CharFilter, value: Char): CharList {
        val size = this.size
        for (i in 0 until size) {
            if (f.accept(get(i))) {
                set(i, value)
            }
        }
        return this
    }

    fun binarySearch(f: CharFilter): Int {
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

    fun moreOrEqual(value: Char): Int {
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

    fun moreOrEqual(value: Char, c: CharComparator): Int {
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

    fun more(value: Char): Int {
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

    fun more(value: Char, c: CharComparator): Int {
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
    fun subList(from: Int, to: Int): CharList {
        val self = this
        if (from < 0 || from > to || to > size) {
            throw IndexOutOfBoundsException("from = " + from + ", to = " + to + ", size = " + size)
        }
        return object : CharList {
            private val shift = from
            private val length = to - from

            override val size: Int
                get() = length

            override fun get(index: Int): Char {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                return self.get(index + shift)
            }

            override fun addAt(index: Int, value: Char) {
                throw UnsupportedOperationException()
            }

            override fun removeAt(index: Int) {
                throw UnsupportedOperationException()
            }

            override fun set(index: Int, value: Char) {
                if (index < 0 || index >= length) {
                    throw IndexOutOfBoundsException("at = " + index + ", size = " + length)
                }
                self.set(index + shift, value)
            }

            override fun compute(): CharList = CharArrayList(this)
        }
    }
}
