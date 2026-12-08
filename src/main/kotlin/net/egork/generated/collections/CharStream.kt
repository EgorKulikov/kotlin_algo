package net.egork.generated.collections

import net.egork.generated.collections.comparator.CharComparator
import net.egork.generated.collections.function.CharCharToCharFunction
import net.egork.generated.collections.function.CharCharToDoubleFunction
import net.egork.generated.collections.function.CharCharToIntFunction
import net.egork.generated.collections.function.CharCharToLongFunction
import net.egork.generated.collections.function.CharDoubleToCharFunction
import net.egork.generated.collections.function.CharDoubleToDoubleFunction
import net.egork.generated.collections.function.CharDoubleToIntFunction
import net.egork.generated.collections.function.CharDoubleToLongFunction
import net.egork.generated.collections.function.CharFilter
import net.egork.generated.collections.function.CharIntToCharFunction
import net.egork.generated.collections.function.CharIntToDoubleFunction
import net.egork.generated.collections.function.CharIntToIntFunction
import net.egork.generated.collections.function.CharIntToLongFunction
import net.egork.generated.collections.function.CharLongToCharFunction
import net.egork.generated.collections.function.CharLongToDoubleFunction
import net.egork.generated.collections.function.CharLongToIntFunction
import net.egork.generated.collections.function.CharLongToLongFunction
import net.egork.generated.collections.function.CharTask
import net.egork.generated.collections.function.CharToCharFunction
import net.egork.generated.collections.function.CharToDoubleFunction
import net.egork.generated.collections.function.CharToIntFunction
import net.egork.generated.collections.function.CharToLongFunction
import net.egork.generated.collections.function.DoubleCharToDoubleFunction
import net.egork.generated.collections.function.IntCharToIntFunction
import net.egork.generated.collections.function.LongCharToLongFunction
import net.egork.generated.collections.iterator.CharIterator
import net.egork.generated.collections.iterator.DoubleIterator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.iterator.LongIterator
import net.egork.generated.collections.list.CharArrayList

fun interface CharStream : Iterable<Char>, Comparable<CharStream> {
    //abstract
    fun charIterator(): CharIterator

    //base
    override fun iterator(): Iterator<Char> {
        return object : Iterator<Char> {
            private val it = charIterator()

            override fun hasNext(): Boolean = it.isValid

            override fun next(): Char {
                val result = it.value
                it.advance()
                return result
            }
        }
    }

    fun first(): Char = charIterator().value

    fun compute(): CharCollection = CharArrayList(this)

    override fun compareTo(other: CharStream): Int {
        val it = charIterator()
        val jt = other.charIterator()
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
    fun forEach(task: CharTask) {
        val it = charIterator()
        while (it.isValid) {
            task.process(it.value)
            it.advance()
        }
    }

    fun contains(value: Char): Boolean {
        val it = charIterator()
        while (it.isValid) {
            if (it.value == value) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun contains(filter: CharFilter): Boolean {
        val it = charIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun count(value: Char): Int {
        var result = 0
        val it = charIterator()
        while (it.isValid) {
            if (it.value == value) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun count(filter: CharFilter): Int {
        var result = 0
        val it = charIterator()
        while (it.isValid) {
            if (filter.accept(it.value)) {
                result++
            }
            it.advance()
        }
        return result
    }

    fun min(): Char {
        var result = Char.MAX_VALUE
        val it = charIterator()
        while (it.isValid) {
            val current = it.value
            if (current < result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun min(comparator: CharComparator): Char {
        var result = Char.MAX_VALUE
        val it = charIterator()
        while (it.isValid) {
            val current = it.value
            if (result == Char.MAX_VALUE || comparator.compare(result, current) > 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(): Char {
        var result = Char.MIN_VALUE
        val it = charIterator()
        while (it.isValid) {
            val current = it.value
            if (current > result) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun max(comparator: CharComparator): Char {
        var result = Char.MAX_VALUE
        val it = charIterator()
        while (it.isValid) {
            val current = it.value
            if (result == Char.MAX_VALUE || comparator.compare(result, current) < 0) {
                result = current
            }
            it.advance()
        }
        return result
    }

    fun sum(): Int {
        var result = 0
        val it = charIterator()
        while (it.isValid) {
            result += it.value.code
            it.advance()
        }
        return result
    }

    fun qty(bound: Int): IntArray {
        val result = IntArray(bound)
        val it = charIterator()
        while (it.isValid) {
            result[it.value.code]++
            it.advance()
        }
        return result
    }

    fun qty(): IntArray = qty(max().code + 1)

    fun allOf(f: CharFilter): Boolean {
        val it = charIterator()
        while (it.isValid) {
            if (!f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun anyOf(f: CharFilter): Boolean {
        val it = charIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return true
            }
            it.advance()
        }
        return false
    }

    fun noneOf(f: CharFilter): Boolean {
        val it = charIterator()
        while (it.isValid) {
            if (f.accept(it.value)) {
                return false
            }
            it.advance()
        }
        return true
    }

    fun reduce(f: CharCharToCharFunction): Char {
        val it = charIterator()
        if (!it.isValid) {
            return Char.MAX_VALUE
        }
        var result = it.value
        while (it.advance()) {
            result = f.value(result, it.value)
        }
        return result
    }

    fun reduce(initial: Double, f: DoubleCharToDoubleFunction): Double {
        var result = initial
        val it = charIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Int, f: IntCharToIntFunction): Int {
        var result = initial
        val it = charIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Long, f: LongCharToLongFunction): Long {
        var result = initial
        val it = charIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    fun reduce(initial: Char, f: CharCharToCharFunction): Char {
        var result = initial
        val it = charIterator()
        while (it.isValid) {
            result = f.value(result, it.value)
            it.advance()
        }
        return result
    }

    //views
    fun union(other: CharStream): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val first = self.charIterator()
                private var second: CharIterator? = if (first.isValid) null else other.charIterator()

                override val value: Char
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
                        second = other.charIterator()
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

    fun filter(f: CharFilter): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.charIterator()

                init {
                    skip()
                }

                private fun skip() {
                    while (it.isValid && !f.accept(it.value)) {
                        it.advance()
                    }
                }

                override val value: Char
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

    fun map(function: CharToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.charIterator()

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

    fun map(function: CharToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.charIterator()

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

    fun map(function: CharToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.charIterator()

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

    fun map(function: CharToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.charIterator()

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

    fun join(other: DoubleStream, f: CharDoubleToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.charIterator()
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

    fun join(other: DoubleStream, f: CharDoubleToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.charIterator()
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

    fun join(other: DoubleStream, f: CharDoubleToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.charIterator()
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

    fun join(other: DoubleStream, f: CharDoubleToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.charIterator()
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

    fun join(other: IntStream, f: CharIntToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.charIterator()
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

    fun join(other: IntStream, f: CharIntToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.charIterator()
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

    fun join(other: IntStream, f: CharIntToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.charIterator()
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

    fun join(other: IntStream, f: CharIntToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.charIterator()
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

    fun join(other: LongStream, f: CharLongToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.charIterator()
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

    fun join(other: LongStream, f: CharLongToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.charIterator()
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

    fun join(other: LongStream, f: CharLongToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.charIterator()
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

    fun join(other: LongStream, f: CharLongToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.charIterator()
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

    fun join(other: CharStream, f: CharCharToDoubleFunction): DoubleStream {
        val self = this
        return DoubleStream {
            object : DoubleIterator {
                private val it = self.charIterator()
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

    fun join(other: CharStream, f: CharCharToIntFunction): IntStream {
        val self = this
        return IntStream {
            object : IntIterator {
                private val it = self.charIterator()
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

    fun join(other: CharStream, f: CharCharToLongFunction): LongStream {
        val self = this
        return LongStream {
            object : LongIterator {
                private val it = self.charIterator()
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

    fun join(other: CharStream, f: CharCharToCharFunction): CharStream {
        val self = this
        return CharStream {
            object : CharIterator {
                private val it = self.charIterator()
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
