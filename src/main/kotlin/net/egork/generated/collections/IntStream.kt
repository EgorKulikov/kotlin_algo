package net.egork.generated.collections

import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.function.CharIntToCharFunction
import net.egork.generated.collections.function.DoubleIntToDoubleFunction
import net.egork.generated.collections.function.IntCharToCharFunction
import net.egork.generated.collections.function.IntCharToDoubleFunction
import net.egork.generated.collections.function.IntCharToIntFunction
import net.egork.generated.collections.function.IntCharToLongFunction
import net.egork.generated.collections.function.IntDoubleToCharFunction
import net.egork.generated.collections.function.IntDoubleToDoubleFunction
import net.egork.generated.collections.function.IntDoubleToIntFunction
import net.egork.generated.collections.function.IntDoubleToLongFunction
import net.egork.generated.collections.function.IntFilter
import net.egork.generated.collections.function.IntIntToCharFunction
import net.egork.generated.collections.function.IntIntToDoubleFunction
import net.egork.generated.collections.function.IntIntToIntFunction
import net.egork.generated.collections.function.IntIntToLongFunction
import net.egork.generated.collections.function.IntLongToCharFunction
import net.egork.generated.collections.function.IntLongToDoubleFunction
import net.egork.generated.collections.function.IntLongToIntFunction
import net.egork.generated.collections.function.IntLongToLongFunction
import net.egork.generated.collections.function.IntTask
import net.egork.generated.collections.function.IntToCharFunction
import net.egork.generated.collections.function.IntToDoubleFunction
import net.egork.generated.collections.function.IntToIntFunction
import net.egork.generated.collections.function.IntToLongFunction
import net.egork.generated.collections.function.LongIntToLongFunction
import net.egork.generated.collections.iterator.CharIterator
import net.egork.generated.collections.iterator.DoubleIterator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.iterator.LongIterator
import net.egork.generated.collections.list.IntArrayList

fun interface IntStream : Iterable<Int>, Comparable<IntStream> {
    //abstract
    fun intIterator(): IntIterator

    //base
    override fun iterator(): Iterator<Int> {
        return object : Iterator<Int> {
            private val it = intIterator()

            override fun hasNext(): Boolean = it.isValid

            override fun next(): Int {
                val result = it.value
                it.advance()
                return result
            }
        }
    }

    fun first(): Int = intIterator().value

    fun compute(): IntCollection = IntArrayList(this)

    override fun compareTo(other: IntStream): Int {
        val it = intIterator()
        val jt = other.intIterator()
        while (it.isValid && jt.isValid) {
            val i = it.value
            val j = jt.value
            if (i < j) {
                return -1
            } else if (i > j) {
                return 1
            }
            it.advance()
            jt.advance()
        }
        if (it.isValid) {
            return 1
        }
        if (jt.isValid) {
            return -1
        }
        return 0
    }

    //algorithms
    fun forEach(task: IntTask) {
        val it = intIterator()
        while (it.isValid) {
            task.process(it.value)
            it.advance()
        }
    }

    fun contains(value: Int): Boolean {
        val it = intIterator()
        while (it.isValid) {
            if (it.value == value) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun contains(filter: IntFilter): Boolean {
        val it = intIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun count(value: Int): Int {
        var result = 0
        val it = intIterator()
        while (it.isValid) {
            if (it.value == value) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun count(filter: IntFilter): Int {
        var result = 0
        val it = intIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun min(): Int {
        var result = Int.MAX_VALUE
        val it = intIterator()
        while (it.isValid) {
            val current = it.value
            if (current < result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun min(comparator: IntComparator): Int {
        var result = Int.MIN_VALUE
        val it = intIterator()
        while (it.isValid) {
            val current = it.value
            if (result == Int.MIN_VALUE || comparator.compare(result, current) > 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(): Int {
        var result = Int.MIN_VALUE
        val it = intIterator()
        while (it.isValid) {
            val current = it.value
            if (current > result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(comparator: IntComparator): Int {
        var result = Int.MIN_VALUE
        val it = intIterator()
        while (it.isValid) {
            val current = it.value
            if (result == Int.MIN_VALUE || comparator.compare(result, current) < 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun sum(): Long {
        var result = 0L
        val it = intIterator()
        while (it.isValid) {
            result += it.value
            it.advance()
        }
        return result
    }

    fun qty(bound: Int): IntArray {
        val result = IntArray(bound)
        val it = intIterator()
        while (it.isValid) {
            result[it.value]++
            it.advance()
        }
        return result
    }

    fun qty(): IntArray = qty(max() + 1)

    fun allOf(f: IntFilter): Boolean {
        val it = intIterator()
        while (it.isValid) {
            if (!f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun anyOf(f: IntFilter): Boolean {
        val it = intIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun noneOf(f: IntFilter): Boolean {
        val it = intIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun reduce(f: IntIntToIntFunction): Int {
        val it = intIterator()
        if (!it.isValid) {
            return Int.MIN_VALUE
        }
        var result = it.value
        while (it.advance()) {
            result = f.value(result, it.value)
        }
        return result
    }

    fun reduce(initial: Double, f: DoubleIntToDoubleFunction): Double {
        var result = initial
        val it = intIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Int, f: IntIntToIntFunction): Int {
        var result = initial
        val it = intIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Long, f: LongIntToLongFunction): Long {
        var result = initial
        val it = intIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Char, f: CharIntToCharFunction): Char {
        var result = initial
        val it = intIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    //views
    fun union(other: IntStream): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val first = self.intIterator()
                private var second: IntIterator? = if (first.isValid) null else other.intIterator()

                override val value: Int
                    get() {
                        if (first.isValid) {
                            return first.value
                        }
                        return second!!.value
                    }

                override fun advance(): Boolean {
                    if (first.isValid) {
                        first.advance()
                        if (first.isValid) {
                            return true
                        }
                        second = other.intIterator()
                        return second!!.isValid
                    } else {
                        return second!!.advance()
                    }
                }

                override val isValid: Boolean
                    get() = first.isValid || second!!.isValid

                override fun remove() {
                    if (first.isValid) {
                        first.remove()
                    } else {
                        second!!.remove()
                    }
                }
            }
        }
    }

    fun filter(f: IntFilter): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.intIterator()

                init {
                    skip()
                }

                private fun skip() {
                    while (it.isValid && !f.accept(it.value)) {
                        it.advance()
                    }
                }

                override val value: Int
                    get() = it.value

                override fun advance(): Boolean {
                    it.advance()
                    skip()
                    return isValid
                }

                override val isValid: Boolean
                    get() = it.isValid

                override fun remove() {
                    it.remove()
                }
            }
        }
    }

    fun map(function: IntToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.intIterator()

                override val value: Double
                    get() = function.value(it.value)

                override fun advance(): Boolean = it.advance()

                override val isValid: Boolean
                    get() = it.isValid

                override fun remove() {
                    it.remove()
                }
            }
        }
    }

    fun map(function: IntToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.intIterator()

                override val value: Int
                    get() = function.value(it.value)

                override fun advance(): Boolean = it.advance()

                override val isValid: Boolean
                    get() = it.isValid

                override fun remove() {
                    it.remove()
                }
            }
        }
    }

    fun map(function: IntToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.intIterator()

                override val value: Long
                    get() = function.value(it.value)

                override fun advance(): Boolean = it.advance()

                override val isValid: Boolean
                    get() = it.isValid

                override fun remove() {
                    it.remove()
                }
            }
        }
    }

    fun map(function: IntToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.intIterator()

                override val value: Char
                    get() = function.value(it.value)

                override fun advance(): Boolean = it.advance()

                override val isValid: Boolean
                    get() = it.isValid

                override fun remove() {
                    it.remove()
                }
            }
        }
    }

    fun join(other: DoubleStream, f: IntDoubleToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.intIterator()
                private val jt = other.doubleIterator()

                override val value: Double
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: DoubleStream, f: IntDoubleToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.intIterator()
                private val jt = other.doubleIterator()

                override val value: Int
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: DoubleStream, f: IntDoubleToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.intIterator()
                private val jt = other.doubleIterator()

                override val value: Long
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: DoubleStream, f: IntDoubleToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.intIterator()
                private val jt = other.doubleIterator()

                override val value: Char
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: IntStream, f: IntIntToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.intIterator()
                private val jt = other.intIterator()

                override val value: Double
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: IntStream, f: IntIntToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.intIterator()
                private val jt = other.intIterator()

                override val value: Int
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: IntStream, f: IntIntToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.intIterator()
                private val jt = other.intIterator()

                override val value: Long
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: IntStream, f: IntIntToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.intIterator()
                private val jt = other.intIterator()

                override val value: Char
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: LongStream, f: IntLongToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.intIterator()
                private val jt = other.longIterator()

                override val value: Double
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: LongStream, f: IntLongToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.intIterator()
                private val jt = other.longIterator()

                override val value: Int
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: LongStream, f: IntLongToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.intIterator()
                private val jt = other.longIterator()

                override val value: Long
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: LongStream, f: IntLongToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.intIterator()
                private val jt = other.longIterator()

                override val value: Char
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: CharStream, f: IntCharToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.intIterator()
                private val jt = other.charIterator()

                override val value: Double
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: CharStream, f: IntCharToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.intIterator()
                private val jt = other.charIterator()

                override val value: Int
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: CharStream, f: IntCharToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.intIterator()
                private val jt = other.charIterator()

                override val value: Long
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }

    fun join(other: CharStream, f: IntCharToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.intIterator()
                private val jt = other.charIterator()

                override val value: Char
                    get() = f.value(it.value, jt.value)

                override fun advance(): Boolean = it.advance() && jt.advance()

                override val isValid: Boolean
                    get() = it.isValid && jt.isValid

                override fun remove() {
                    it.remove()
                    jt.remove()
                }
            }
        }
    }
}
