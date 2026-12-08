package net.egork.generated.collections.set

import net.egork.generated.collections.DoubleAbstractStream
import net.egork.generated.collections.DoubleCollection
import net.egork.generated.collections.hashing.hash
import net.egork.generated.collections.iterator.DoubleIterator
import net.egork.generated.collections.list.DoubleArrayWrapper
import net.egork.numbers.gcd
import java.util.Random

class DoubleHashSet(capacity: Int) : DoubleAbstractStream(), DoubleSet {
    override var size = 0
        private set
    private var realSize = 0
    private var values: DoubleArray
    private var present: ByteArray
    private var step = 0
    private val ratio: Int

    init {
        val cap = maxOf(capacity, 3)
        values = DoubleArray(cap)
        present = ByteArray(cap)
        ratio = 2
        initStep(cap)
    }

    constructor() : this(3)

    constructor(c: DoubleCollection) : this(c.size) {
        addAll(c)
    }

    constructor(arr: DoubleArray) : this(DoubleArrayWrapper(arr))

    private fun initStep(capacity: Int) {
        step = RND.nextInt(capacity - 2) + 1
        while (gcd(step, capacity) != 1) {
            step++
        }
    }

    override fun doubleIterator(): DoubleIterator {
        return object : DoubleIterator {
            private var position = if (size == 0) values.size else -1

            override val value: Double
                get() {
                    if (position == -1) {
                        advance()
                    }
                    if (position >= values.size) {
                        throw NoSuchElementException()
                    }
                    if ((present[position].toInt() and PRESENT_MASK) == 0) {
                        throw IllegalStateException()
                    }
                    return values[position]
                }

            override fun advance(): Boolean {
                if (position >= values.size) {
                    throw NoSuchElementException()
                }
                position++
                while (position < values.size && (present[position].toInt() and PRESENT_MASK) == 0) {
                    position++
                }
                return isValid
            }

            override val isValid: Boolean
                get() = position < values.size

            override fun remove() {
                if ((present[position].toInt() and PRESENT_MASK) == 0) {
                    throw IllegalStateException()
                }
                present[position] = REMOVED_MASK.toByte()
            }
        }
    }

    override fun add(value: Double) {
        ensureCapacity((realSize + 1) * ratio + 2)
        var current = getHash(value)
        while (present[current].toInt() != 0) {
            if ((present[current].toInt() and PRESENT_MASK) != 0 && values[current] == value) {
                return
            }
            current += step
            if (current >= values.size) {
                current -= values.size
            }
        }
        while ((present[current].toInt() and PRESENT_MASK) != 0) {
            current += step
            if (current >= values.size) {
                current -= values.size
            }
        }
        if (present[current].toInt() == 0) {
            realSize++
        }
        present[current] = PRESENT_MASK.toByte()
        values[current] = value
        size++
    }

    private fun getHash(value: Double): Int {
        val h = hash(value)
        var result = h
        for (i in SHIFTS) {
            result = result xor (h shr i)
        }
        result %= values.size
        if (result < 0) {
            result += values.size
        }
        return result
    }

    private fun ensureCapacity(capacity: Int) {
        if (values.size < capacity) {
            rebuild(maxOf(capacity * 2, values.size))
        }
    }

    private fun squish() {
        if (values.size > size * ratio * 2 + 10) {
            rebuild(size * ratio + 3)
        }
    }

    private fun rebuild(capacity: Int) {
        initStep(capacity)
        val oldValues = values
        val oldPresent = present
        values = DoubleArray(capacity)
        present = ByteArray(capacity)
        size = 0
        realSize = 0
        for (i in oldValues.indices) {
            if ((oldPresent[i].toInt() and PRESENT_MASK) == PRESENT_MASK) {
                add(oldValues[i])
            }
        }
    }

    override fun remove(value: Double): Boolean {
        var current = getHash(value)
        while (present[current].toInt() != 0) {
            if (values[current] == value && (present[current].toInt() and PRESENT_MASK) != 0) {
                present[current] = REMOVED_MASK.toByte()
                size--
                squish()
                return true
            }
            current += step
            if (current >= values.size) {
                current -= values.size
            }
        }
        return false
    }

    override fun contains(value: Double): Boolean {
        var current = getHash(value)
        while (present[current].toInt() != 0) {
            if (values[current] == value && (present[current].toInt() and PRESENT_MASK) != 0) {
                return true
            }
            current += step
            if (current >= values.size) {
                current -= values.size
            }
        }
        return false
    }

    private companion object {
        private val RND = Random()
        private val SHIFTS = IntArray(4)
        private const val PRESENT_MASK = 1
        private const val REMOVED_MASK = 2

        init {
            for (i in 0 until 4) {
                SHIFTS[i] = RND.nextInt(31) + 1
            }
        }
    }
}
