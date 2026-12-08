package net.egork.collections

/**
 * Wavelet matrix over a static sequence of non-negative `Long` values: k-th smallest, counting and
 * predecessor/successor by value on a range of positions, O(bits) each where `bits` is the bit length of the
 * largest value (compress coordinates first to make it `log n`). Build is O(n * bits), memory `n * bits` bits.
 * Positions are 0-based, position ranges and value ranges are half-open.
 */
class WaveletMatrix(values: LongArray) {
    private val n = values.size
    private val bits: Int
    // per level (most significant bit first): the bits, and the number of ones before each 64-bit word
    private val words: Array<LongArray>
    private val before: Array<IntArray>
    private val zeros: IntArray

    init {
        var max = 0L
        for (v in values) {
            require(v >= 0) { "negative value" }
            if (v > max) {
                max = v
            }
        }
        bits = maxOf(1, 64 - max.countLeadingZeroBits())
        words = Array(bits) { LongArray((n shr 6) + 1) }
        before = Array(bits) { IntArray((n shr 6) + 1) }
        zeros = IntArray(bits)
        var cur = values.copyOf()
        var next = LongArray(n)
        for (i in 0 until bits) {
            val level = bits - 1 - i
            val w = words[i]
            for (j in 0 until n) {
                if ((cur[j] ushr level) and 1L != 0L) {
                    w[j shr 6] = w[j shr 6] or (1L shl (j and 63))
                }
            }
            val b = before[i]
            var ones = 0
            for (j in w.indices) {
                b[j] = ones
                ones += w[j].countOneBits()
            }
            zeros[i] = n - ones
            // stable partition: zeros first, then ones
            var zeroAt = 0
            var oneAt = n - ones
            for (j in 0 until n) {
                val v = cur[j]
                if ((v ushr level) and 1L != 0L) {
                    next[oneAt++] = v
                } else {
                    next[zeroAt++] = v
                }
            }
            val t = cur
            cur = next
            next = t
        }
    }

    val length: Int get() = n

    // number of zero bits among the first `at` positions of level i
    private fun rank0(i: Int, at: Int): Int =
        at - before[i][at shr 6] - (words[i][at shr 6] and ((1L shl (at and 63)) - 1)).countOneBits()

    /** [k]-th smallest (0-based) value among positions `[from, to)`; requires `0 <= k < to - from`. */
    fun kthSmallest(from: Int, to: Int, k: Int): Long {
        require(k >= 0 && k < to - from) { "k out of range" }
        var l = from
        var r = to
        var rem = k
        var res = 0L
        for (i in 0 until bits) {
            val l0 = rank0(i, l)
            val r0 = rank0(i, r)
            val z = r0 - l0
            if (rem < z) {
                l = l0
                r = r0
            } else {
                rem -= z
                res = res or (1L shl (bits - 1 - i))
                l = zeros[i] + (l - l0)
                r = zeros[i] + (r - r0)
            }
        }
        return res
    }

    /** [k]-th largest (0-based) value among positions `[from, to)`; requires `0 <= k < to - from`. */
    fun kthLargest(from: Int, to: Int, k: Int): Long = kthSmallest(from, to, to - from - 1 - k)

    /** Number of positions in `[from, to)` whose value is `< upper`. */
    fun countLess(from: Int, to: Int, upper: Long): Int {
        if (from >= to || upper <= 0) {
            return 0
        }
        if (upper ushr bits != 0L) {
            return to - from
        }
        var l = from
        var r = to
        var res = 0
        for (i in 0 until bits) {
            val l0 = rank0(i, l)
            val r0 = rank0(i, r)
            if ((upper ushr (bits - 1 - i)) and 1L != 0L) {
                res += r0 - l0
                l = zeros[i] + (l - l0)
                r = zeros[i] + (r - r0)
            } else {
                l = l0
                r = r0
            }
        }
        return res
    }

    /** Number of positions in `[from, to)` whose value is in `[lower, upper)`. */
    fun countBetween(from: Int, to: Int, lower: Long, upper: Long): Int {
        if (lower >= upper) {
            return 0
        }
        return countLess(from, to, upper) - countLess(from, to, lower)
    }

    /** Number of occurrences of [value] among positions `[from, to)`. */
    fun frequency(from: Int, to: Int, value: Long): Int {
        if (value < 0 || from >= to) {
            return 0
        }
        if (value == Long.MAX_VALUE) {
            return to - from - countLess(from, to, value)
        }
        return countLess(from, to, value + 1) - countLess(from, to, value)
    }

    /** Largest value `< upper` among positions `[from, to)`, or `-1` if there is none. */
    fun prevValue(from: Int, to: Int, upper: Long): Long {
        val c = countLess(from, to, upper)
        return if (c == 0) -1 else kthSmallest(from, to, c - 1)
    }

    /** Smallest value `>= lower` among positions `[from, to)`, or `-1` if there is none. */
    fun nextValue(from: Int, to: Int, lower: Long): Long {
        val c = countLess(from, to, lower)
        return if (c >= to - from) -1 else kthSmallest(from, to, c)
    }
}
