package net.egork.generated.collections

import net.egork.generated.collections.comparator.DoubleComparator
import net.egork.generated.collections.function.CharDoubleToCharFunction
import net.egork.generated.collections.function.DoubleCharToCharFunction
import net.egork.generated.collections.function.DoubleCharToDoubleFunction
import net.egork.generated.collections.function.DoubleCharToIntFunction
import net.egork.generated.collections.function.DoubleCharToLongFunction
import net.egork.generated.collections.function.DoubleDoubleToCharFunction
import net.egork.generated.collections.function.DoubleDoubleToDoubleFunction
import net.egork.generated.collections.function.DoubleDoubleToIntFunction
import net.egork.generated.collections.function.DoubleDoubleToLongFunction
import net.egork.generated.collections.function.DoubleFilter
import net.egork.generated.collections.function.DoubleIntToCharFunction
import net.egork.generated.collections.function.DoubleIntToDoubleFunction
import net.egork.generated.collections.function.DoubleIntToIntFunction
import net.egork.generated.collections.function.DoubleIntToLongFunction
import net.egork.generated.collections.function.DoubleLongToCharFunction
import net.egork.generated.collections.function.DoubleLongToDoubleFunction
import net.egork.generated.collections.function.DoubleLongToIntFunction
import net.egork.generated.collections.function.DoubleLongToLongFunction
import net.egork.generated.collections.function.DoubleTask
import net.egork.generated.collections.function.DoubleToCharFunction
import net.egork.generated.collections.function.DoubleToDoubleFunction
import net.egork.generated.collections.function.DoubleToIntFunction
import net.egork.generated.collections.function.DoubleToLongFunction
import net.egork.generated.collections.function.IntDoubleToIntFunction
import net.egork.generated.collections.function.LongDoubleToLongFunction
import net.egork.generated.collections.iterator.CharIterator
import net.egork.generated.collections.iterator.DoubleIterator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.iterator.LongIterator
import net.egork.generated.collections.list.DoubleArrayList

fun interface DoubleStream : Iterable<Double>, Comparable<DoubleStream> {
    //abstract
    fun doubleIterator(): DoubleIterator

    //base
    override fun iterator(): Iterator<Double> {
        return object : Iterator<Double> {
            private val it = doubleIterator()

            override fun hasNext(): Boolean = it.isValid

            override fun next(): Double {
                val result = it.value
                it.advance()
                return result
            }
        }
    }

    fun first(): Double = doubleIterator().value

    fun compute(): DoubleCollection = DoubleArrayList(this)

    override fun compareTo(other: DoubleStream): Int {
        val it = doubleIterator()
        val jt = other.doubleIterator()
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
    fun forEach(task: DoubleTask) {
        val it = doubleIterator()
        while (it.isValid) {
            task.process(it.value)
            it.advance()
        }
    }

    fun contains(value: Double): Boolean {
        val it = doubleIterator()
        while (it.isValid) {
            if (it.value == value) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun contains(filter: DoubleFilter): Boolean {
        val it = doubleIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun count(value: Double): Int {
        var result = 0
        val it = doubleIterator()
        while (it.isValid) {
            if (it.value == value) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun count(filter: DoubleFilter): Int {
        var result = 0
        val it = doubleIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun min(): Double {
        var result = Double.POSITIVE_INFINITY
        val it = doubleIterator()
        while (it.isValid) {
            val current = it.value
            if (current < result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun min(comparator: DoubleComparator): Double {
        var result = java.lang.Double.MIN_NORMAL
        val it = doubleIterator()
        while (it.isValid) {
            val current = it.value
            if (result == java.lang.Double.MIN_NORMAL || comparator.compare(result, current) > 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(): Double {
        var result = Double.NEGATIVE_INFINITY
        val it = doubleIterator()
        while (it.isValid) {
            val current = it.value
            if (current > result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(comparator: DoubleComparator): Double {
        var result = java.lang.Double.MIN_NORMAL
        val it = doubleIterator()
        while (it.isValid) {
            val current = it.value
            if (result == java.lang.Double.MIN_NORMAL || comparator.compare(result, current) < 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun sum(): Double {
        var result = 0.0
        val it = doubleIterator()
        while (it.isValid) {
            result += it.value
            it.advance()
        }
        return result
    }

    fun qty(bound: Int): IntArray {
        val result = IntArray(bound)
        val it = doubleIterator()
        while (it.isValid) {
            result[it.value.toInt()]++
            it.advance()
        }
        return result
    }

    fun qty(): IntArray = qty((max() + 1).toInt())

    fun allOf(f: DoubleFilter): Boolean {
        val it = doubleIterator()
        while (it.isValid) {
            if (!f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun anyOf(f: DoubleFilter): Boolean {
        val it = doubleIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun noneOf(f: DoubleFilter): Boolean {
        val it = doubleIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun reduce(f: DoubleDoubleToDoubleFunction): Double {
        val it = doubleIterator()
        if (!it.isValid) {
            return java.lang.Double.MIN_NORMAL
        }
        var result = it.value
        while (it.advance()) {
            result = f.value(result, it.value)
        }
        return result
    }

    fun reduce(initial: Double, f: DoubleDoubleToDoubleFunction): Double {
        var result = initial
        val it = doubleIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Int, f: IntDoubleToIntFunction): Int {
        var result = initial
        val it = doubleIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Long, f: LongDoubleToLongFunction): Long {
        var result = initial
        val it = doubleIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Char, f: CharDoubleToCharFunction): Char {
        var result = initial
        val it = doubleIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    //views
    fun union(other: DoubleStream): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val first = self.doubleIterator()
                private var second: DoubleIterator? = if (first.isValid) null else other.doubleIterator()

                override val value: Double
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
                        second = other.doubleIterator()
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

    fun filter(f: DoubleFilter): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.doubleIterator()

                init {
                    skip()
                }

                private fun skip() {
                    while (it.isValid && !f.accept(it.value)) {
                        it.advance()
                    }
                }

                override val value: Double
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

    fun map(function: DoubleToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.doubleIterator()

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

    fun map(function: DoubleToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.doubleIterator()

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

    fun map(function: DoubleToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.doubleIterator()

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

    fun map(function: DoubleToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.doubleIterator()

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

    fun join(other: DoubleStream, f: DoubleDoubleToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.doubleIterator()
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

    fun join(other: DoubleStream, f: DoubleDoubleToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.doubleIterator()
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

    fun join(other: DoubleStream, f: DoubleDoubleToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.doubleIterator()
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

    fun join(other: DoubleStream, f: DoubleDoubleToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.doubleIterator()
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

    fun join(other: IntStream, f: DoubleIntToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.doubleIterator()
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

    fun join(other: IntStream, f: DoubleIntToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.doubleIterator()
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

    fun join(other: IntStream, f: DoubleIntToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.doubleIterator()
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

    fun join(other: IntStream, f: DoubleIntToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.doubleIterator()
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

    fun join(other: LongStream, f: DoubleLongToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.doubleIterator()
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

    fun join(other: LongStream, f: DoubleLongToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.doubleIterator()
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

    fun join(other: LongStream, f: DoubleLongToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.doubleIterator()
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

    fun join(other: LongStream, f: DoubleLongToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.doubleIterator()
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

    fun join(other: CharStream, f: DoubleCharToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.doubleIterator()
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

    fun join(other: CharStream, f: DoubleCharToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.doubleIterator()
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

    fun join(other: CharStream, f: DoubleCharToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.doubleIterator()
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

    fun join(other: CharStream, f: DoubleCharToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.doubleIterator()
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
