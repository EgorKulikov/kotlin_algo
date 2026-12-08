package net.egork.generated.collections

import net.egork.generated.collections.comparator.LongComparator
import net.egork.generated.collections.function.CharLongToCharFunction
import net.egork.generated.collections.function.DoubleLongToDoubleFunction
import net.egork.generated.collections.function.IntLongToIntFunction
import net.egork.generated.collections.function.LongCharToCharFunction
import net.egork.generated.collections.function.LongCharToDoubleFunction
import net.egork.generated.collections.function.LongCharToIntFunction
import net.egork.generated.collections.function.LongCharToLongFunction
import net.egork.generated.collections.function.LongDoubleToCharFunction
import net.egork.generated.collections.function.LongDoubleToDoubleFunction
import net.egork.generated.collections.function.LongDoubleToIntFunction
import net.egork.generated.collections.function.LongDoubleToLongFunction
import net.egork.generated.collections.function.LongFilter
import net.egork.generated.collections.function.LongIntToCharFunction
import net.egork.generated.collections.function.LongIntToDoubleFunction
import net.egork.generated.collections.function.LongIntToIntFunction
import net.egork.generated.collections.function.LongIntToLongFunction
import net.egork.generated.collections.function.LongLongToCharFunction
import net.egork.generated.collections.function.LongLongToDoubleFunction
import net.egork.generated.collections.function.LongLongToIntFunction
import net.egork.generated.collections.function.LongLongToLongFunction
import net.egork.generated.collections.function.LongTask
import net.egork.generated.collections.function.LongToCharFunction
import net.egork.generated.collections.function.LongToDoubleFunction
import net.egork.generated.collections.function.LongToIntFunction
import net.egork.generated.collections.function.LongToLongFunction
import net.egork.generated.collections.iterator.CharIterator
import net.egork.generated.collections.iterator.DoubleIterator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.iterator.LongIterator
import net.egork.generated.collections.list.LongArrayList

fun interface LongStream : Iterable<Long>, Comparable<LongStream> {
    //abstract
    fun longIterator(): LongIterator

    //base
    override fun iterator(): Iterator<Long> {
        return object : Iterator<Long> {
            private val it = longIterator()

            override fun hasNext(): Boolean = it.isValid

            override fun next(): Long {
                val result = it.value
                it.advance()
                return result
            }
        }
    }

    fun first(): Long = longIterator().value

    fun compute(): LongCollection = LongArrayList(this)

    override fun compareTo(other: LongStream): Int {
        val it = longIterator()
        val jt = other.longIterator()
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
    fun forEach(task: LongTask) {
        val it = longIterator()
        while (it.isValid) {
            task.process(it.value)
            it.advance()
        }
    }

    fun contains(value: Long): Boolean {
        val it = longIterator()
        while (it.isValid) {
            if (it.value == value) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun contains(filter: LongFilter): Boolean {
        val it = longIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun count(value: Long): Int {
        var result = 0
        val it = longIterator()
        while (it.isValid) {
            if (it.value == value) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun count(filter: LongFilter): Int {
        var result = 0
        val it = longIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun min(): Long {
        var result = Long.MAX_VALUE
        val it = longIterator()
        while (it.isValid) {
            val current = it.value
            if (current < result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun min(comparator: LongComparator): Long {
        var result = Long.MIN_VALUE
        val it = longIterator()
        while (it.isValid) {
            val current = it.value
            if (result == Long.MIN_VALUE || comparator.compare(result, current) > 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(): Long {
        var result = Long.MIN_VALUE
        val it = longIterator()
        while (it.isValid) {
            val current = it.value
            if (current > result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(comparator: LongComparator): Long {
        var result = Long.MIN_VALUE
        val it = longIterator()
        while (it.isValid) {
            val current = it.value
            if (result == Long.MIN_VALUE || comparator.compare(result, current) < 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun sum(): Long {
        var result = 0L
        val it = longIterator()
        while (it.isValid) {
            result += it.value
            it.advance()
        }
        return result
    }

    fun qty(bound: Int): IntArray {
        val result = IntArray(bound)
        val it = longIterator()
        while (it.isValid) {
            result[it.value.toInt()]++
            it.advance()
        }
        return result
    }

    fun qty(): IntArray = qty((max() + 1).toInt())

    fun allOf(f: LongFilter): Boolean {
        val it = longIterator()
        while (it.isValid) {
            if (!f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun anyOf(f: LongFilter): Boolean {
        val it = longIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun noneOf(f: LongFilter): Boolean {
        val it = longIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun reduce(f: LongLongToLongFunction): Long {
        val it = longIterator()
        if (!it.isValid) {
            return Long.MIN_VALUE
        }
        var result = it.value
        while (it.advance()) {
            result = f.value(result, it.value)
        }
        return result
    }

    fun reduce(initial: Double, f: DoubleLongToDoubleFunction): Double {
        var result = initial
        val it = longIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Int, f: IntLongToIntFunction): Int {
        var result = initial
        val it = longIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Long, f: LongLongToLongFunction): Long {
        var result = initial
        val it = longIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Char, f: CharLongToCharFunction): Char {
        var result = initial
        val it = longIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    //views
    fun union(other: LongStream): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val first = self.longIterator()
                private var second: LongIterator? = if (first.isValid) null else other.longIterator()

                override val value: Long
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
                        second = other.longIterator()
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

    fun filter(f: LongFilter): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.longIterator()

                init {
                    skip()
                }

                private fun skip() {
                    while (it.isValid && !f.accept(it.value)) {
                        it.advance()
                    }
                }

                override val value: Long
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

    fun map(function: LongToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.longIterator()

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

    fun map(function: LongToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.longIterator()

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

    fun map(function: LongToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.longIterator()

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

    fun map(function: LongToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.longIterator()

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

    fun join(other: DoubleStream, f: LongDoubleToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.longIterator()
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

    fun join(other: DoubleStream, f: LongDoubleToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.longIterator()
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

    fun join(other: DoubleStream, f: LongDoubleToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.longIterator()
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

    fun join(other: DoubleStream, f: LongDoubleToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.longIterator()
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

    fun join(other: IntStream, f: LongIntToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.longIterator()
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

    fun join(other: IntStream, f: LongIntToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.longIterator()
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

    fun join(other: IntStream, f: LongIntToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.longIterator()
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

    fun join(other: IntStream, f: LongIntToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.longIterator()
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

    fun join(other: LongStream, f: LongLongToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.longIterator()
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

    fun join(other: LongStream, f: LongLongToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.longIterator()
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

    fun join(other: LongStream, f: LongLongToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.longIterator()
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

    fun join(other: LongStream, f: LongLongToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.longIterator()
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

    fun join(other: CharStream, f: LongCharToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.longIterator()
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

    fun join(other: CharStream, f: LongCharToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.longIterator()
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

    fun join(other: CharStream, f: LongCharToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.longIterator()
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

    fun join(other: CharStream, f: LongCharToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.longIterator()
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
