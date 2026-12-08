package net.egork.collections

/**
 * Fixed-length bit set on 64-bit words with whole-set shifts, and/or/xor and popcount in O(length / 64)
 * (what `java.util.BitSet` lacks is the shifts). Bit indices are 0-based; bits shifted beyond the length are lost.
 * Binary operations require sets of equal length and modify the receiver.
 */
class FastBitSet(private val len: Int) {
    private val data = LongArray((len + 63) shr 6)

    val length: Int get() = len

    fun get(at: Int): Boolean = (data[at shr 6] ushr (at and 63)) and 1L != 0L

    fun set(at: Int) {
        data[at shr 6] = data[at shr 6] or (1L shl (at and 63))
    }

    fun unset(at: Int) {
        data[at shr 6] = data[at shr 6] and (1L shl (at and 63)).inv()
    }

    fun change(at: Int, value: Boolean) {
        if (value) {
            set(at)
        } else {
            unset(at)
        }
    }

    fun flip(at: Int) {
        data[at shr 6] = data[at shr 6] xor (1L shl (at and 63))
    }

    /** Sets the bit, returns its previous value. */
    fun getAndSet(at: Int): Boolean {
        val res = get(at)
        set(at)
        return res
    }

    /** Clears the bit, returns its previous value. */
    fun getAndUnset(at: Int): Boolean {
        val res = get(at)
        unset(at)
        return res
    }

    fun fill(value: Boolean) {
        data.fill(if (value) -1L else 0L)
        fixLast()
    }

    private fun fixLast() {
        if (len and 63 != 0) {
            data[data.size - 1] = data[data.size - 1] and ((1L shl (len and 63)) - 1)
        }
    }

    /** Number of set bits. */
    fun count(): Int {
        var res = 0
        for (word in data) {
            res += word.countOneBits()
        }
        return res
    }

    fun isEmpty(): Boolean {
        for (word in data) {
            if (word != 0L) {
                return false
            }
        }
        return true
    }

    /** Smallest set index `>= from`, or `-1`. */
    fun nextSetBit(from: Int): Int {
        if (from >= len) {
            return -1
        }
        var i = from shr 6
        var word = data[i] and (-1L shl (from and 63))
        while (true) {
            if (word != 0L) {
                return (i shl 6) + word.countTrailingZeroBits()
            }
            if (++i == data.size) {
                return -1
            }
            word = data[i]
        }
    }

    /** Smallest clear index `>= from`, or `-1`. */
    fun nextClearBit(from: Int): Int {
        if (from >= len) {
            return -1
        }
        var i = from shr 6
        var word = data[i].inv() and (-1L shl (from and 63))
        while (true) {
            if (word != 0L) {
                val res = (i shl 6) + word.countTrailingZeroBits()
                return if (res < len) res else -1
            }
            if (++i == data.size) {
                return -1
            }
            word = data[i].inv()
        }
    }

    /** Indices of the set bits in increasing order. */
    fun toArray(): IntArray {
        val res = IntArray(count())
        var at = 0
        for (i in data.indices) {
            var word = data[i]
            while (word != 0L) {
                res[at++] = (i shl 6) + word.countTrailingZeroBits()
                word = word and (word - 1)
            }
        }
        return res
    }

    /** The `i`-th 64-bit word (bits `64 * i .. 64 * i + 63`). */
    fun raw(i: Int): Long = data[i]

    fun copy(): FastBitSet {
        val res = FastBitSet(len)
        System.arraycopy(data, 0, res.data, 0, data.size)
        return res
    }

    fun copyTo(other: FastBitSet) {
        System.arraycopy(data, 0, other.data, 0, data.size)
    }

    fun and(other: FastBitSet) {
        val o = other.data
        for (i in data.indices) {
            data[i] = data[i] and o[i]
        }
    }

    fun or(other: FastBitSet) {
        val o = other.data
        for (i in data.indices) {
            data[i] = data[i] or o[i]
        }
    }

    fun xor(other: FastBitSet) {
        val o = other.data
        for (i in data.indices) {
            data[i] = data[i] xor o[i]
        }
    }

    /** Clears the bits that are set in [other]. */
    fun andNot(other: FastBitSet) {
        val o = other.data
        for (i in data.indices) {
            data[i] = data[i] and o[i].inv()
        }
    }

    /** Flips every bit. */
    fun invert() {
        for (i in data.indices) {
            data[i] = data[i].inv()
        }
        fixLast()
    }

    /** Number of indices set in both sets. */
    fun andCount(other: FastBitSet): Int {
        val o = other.data
        var res = 0
        for (i in data.indices) {
            res += (data[i] and o[i]).countOneBits()
        }
        return res
    }

    fun intersects(other: FastBitSet): Boolean {
        val o = other.data
        for (i in data.indices) {
            if (data[i] and o[i] != 0L) {
                return true
            }
        }
        return false
    }

    fun isSubset(other: FastBitSet): Boolean {
        val o = other.data
        for (i in data.indices) {
            if (data[i] and o[i].inv() != 0L) {
                return false
            }
        }
        return true
    }

    fun isSuperset(other: FastBitSet): Boolean = other.isSubset(this)

    fun same(other: FastBitSet): Boolean = len == other.len && data.contentEquals(other.data)

    /** Moves bit `i` to `i + shift` (towards higher indices). */
    fun shiftLeft(shift: Int) {
        if (shift <= 0) {
            return
        }
        if (shift >= len) {
            data.fill(0L)
            return
        }
        val big = shift shr 6
        val small = shift and 63
        for (i in data.size - 1 downTo 0) {
            var word = 0L
            if (i >= big) {
                word = data[i - big] shl small
                if (small != 0 && i > big) {
                    word = word or (data[i - big - 1] ushr (64 - small))
                }
            }
            data[i] = word
        }
        fixLast()
    }

    /** Moves bit `i` to `i - shift` (towards lower indices). */
    fun shiftRight(shift: Int) {
        if (shift <= 0) {
            return
        }
        if (shift >= len) {
            data.fill(0L)
            return
        }
        val big = shift shr 6
        val small = shift and 63
        val words = data.size
        for (i in 0 until words) {
            var word = 0L
            if (i + big < words) {
                word = data[i + big] ushr small
                if (small != 0 && i + big + 1 < words) {
                    word = word or (data[i + big + 1] shl (64 - small))
                }
            }
            data[i] = word
        }
    }

    /** `this = this or (this shifted left by shift)`, computed from the old value: one knapsack step. */
    fun shiftLeftOr(shift: Int) {
        if (shift <= 0 || shift >= len) {
            return
        }
        val big = shift shr 6
        val small = shift and 63
        for (i in data.size - 1 downTo big) {
            var word = data[i - big] shl small
            if (small != 0 && i > big) {
                word = word or (data[i - big - 1] ushr (64 - small))
            }
            data[i] = data[i] or word
        }
        fixLast()
    }

    /** `this = this or (this shifted right by shift)`, computed from the old value. */
    fun shiftRightOr(shift: Int) {
        if (shift <= 0 || shift >= len) {
            return
        }
        val big = shift shr 6
        val small = shift and 63
        val words = data.size
        for (i in 0 until words - big) {
            var word = data[i + big] ushr small
            if (small != 0 && i + big + 1 < words) {
                word = word or (data[i + big + 1] shl (64 - small))
            }
            data[i] = data[i] or word
        }
    }

    /** `this = this or (other shifted left by shift)`; [other] is not modified and must not be `this`. */
    fun orShiftedLeft(other: FastBitSet, shift: Int) {
        if (shift >= len) {
            return
        }
        val o = other.data
        val big = shift shr 6
        val small = shift and 63
        for (i in data.size - 1 downTo big) {
            var word = o[i - big] shl small
            if (small != 0 && i > big) {
                word = word or (o[i - big - 1] ushr (64 - small))
            }
            data[i] = data[i] or word
        }
        fixLast()
    }
}
