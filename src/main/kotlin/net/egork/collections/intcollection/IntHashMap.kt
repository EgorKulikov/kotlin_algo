package net.egork.collections.intcollection

import net.egork.numbers.gcd
import java.util.Random

class IntHashMap(capacity: Int) {
    var size = 0
        private set
    private var realSize = 0
    private var keys: IntArray
    private var values: IntArray
    private var present: ByteArray
    private var step = 0
    private var ratio: Int
    private var lastKey = 0

    constructor() : this(3)

    init {
        val actualCapacity = maxOf(capacity, 1)
        keys = IntArray(actualCapacity)
        present = ByteArray(actualCapacity)
        values = IntArray(actualCapacity)
        ratio = 2
        initStep(actualCapacity)
    }

    private fun initStep(capacity: Int) {
        step = RND.nextInt(capacity - 2) + 1
        while (gcd(step, capacity) != 1) {
            step++
        }
    }

    fun add(value: Int) {
        throw UnsupportedOperationException()
    }

    fun put(key: Int, value: Int) {
        ensureCapacity((realSize + 1) * ratio + 2)
        var current = getHash(key)
        while (present[current].toInt() != 0) {
            if ((present[current].toInt() and PRESENT_MASK) != 0 && keys[current] == key) {
                values[current] = value
                return
            }
            current += step
            if (current >= values.size) {
                current -= values.size
            }
        }
        while ((present[current].toInt() and PRESENT_MASK) != 0) {
            current += step
            if (current >= keys.size) {
                current -= keys.size
            }
        }
        if (present[current].toInt() == 0) {
            realSize++
        }
        present[current] = PRESENT_MASK.toByte()
        keys[current] = key
        values[current] = value
        size++
        lastKey = current
    }

    private fun getHash(key: Int): Int {
        var result = key
        for (i in SHIFTS) {
            result = result xor (key shr i)
        }
        result %= keys.size
        if (result < 0) {
            result += keys.size
        }
        return result
    }

    private fun ensureCapacity(capacity: Int) {
        if (keys.size < capacity) {
            rebuild(maxOf(capacity * 2, keys.size))
        }
    }

    private fun squish() {
        if (keys.size > size * ratio * 2 + 10) {
            rebuild(size * ratio + 3)
        }
    }

    private fun rebuild(capacity: Int) {
        initStep(capacity)
        val oldKeys = keys
        val oldPresent = present
        val oldValues = values
        keys = IntArray(capacity)
        present = ByteArray(capacity)
        values = IntArray(capacity)
        size = 0
        realSize = 0
        for (i in oldKeys.indices) {
            if ((oldPresent[i].toInt() and PRESENT_MASK) == PRESENT_MASK) {
                put(oldKeys[i], oldValues[i])
            }
        }
    }

    fun remove(value: Int) {
        var current = getHash(value)
        while (present[current].toInt() != 0) {
            if (keys[current] == value && (present[current].toInt() and PRESENT_MASK) != 0) {
                present[current] = REMOVED_MASK.toByte()
                size--
                squish()
                return
            }
            current += step
            if (current >= keys.size) {
                current -= keys.size
            }
        }
    }

    fun contains(key: Int): Boolean {
        var current = getHash(key)
        while (present[current].toInt() != 0) {
            if (keys[current] == key && (present[current].toInt() and PRESENT_MASK) != 0) {
                lastKey = current
                return true
            }
            current += step
            if (current >= keys.size) {
                current -= keys.size
            }
        }
        return false
    }

    fun get(key: Int): Int {
        if ((present[lastKey].toInt() and PRESENT_MASK) != 0 && keys[lastKey] == key) {
            return values[lastKey]
        }
        var current = getHash(key)
        while (present[current].toInt() != 0) {
            if (keys[current] == key && (present[current].toInt() and PRESENT_MASK) != 0) {
                return values[current]
            }
            current += step
            if (current >= keys.size) {
                current -= keys.size
            }
        }
        throw NoSuchElementException()
    }

    companion object {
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
