package net.egork.numbers

import kotlin.math.max

class PrimeFastFourierTransform(private val MOD: Long) {
    private val root: Long
    private val reverseRoot: Long
    private var rootPower: Int = 1
    private var aa: LongArray? = null
    private var bb: LongArray? = null

    init {
        var pw = 0
        while ((MOD - 1) % (2 * rootPower) == 0L) {
            rootPower *= 2
            pw++
        }
        var i = 2
        while (true) {
            if (power(i.toLong(), power(2, (pw - 1).toLong(), MOD - 1), MOD) != 1L &&
                power(i.toLong(), power(2, pw.toLong(), MOD - 1), MOD) == 1L
            ) {
                break
            }
            i++
        }
        root = i.toLong()
        reverseRoot = reverse(i.toLong(), MOD)
    }

    fun multiply(result: LongArray, first: LongArray, second: LongArray, length: Int) {
        var resultSize = Integer.highestOneBit(result.size - 1) shl 2
        resultSize = max(resultSize, 4)
        var aa = this.aa
        var bb = this.bb
        if (aa == null || bb == null || aa.size < resultSize) {
            aa = LongArray(resultSize)
            bb = LongArray(resultSize)
            this.aa = aa
            this.bb = bb
        }
        aa.fill(0, 0, resultSize)
        bb.fill(0, 0, resultSize)
        for (i in 0 until length) {
            aa[i] = first[i]
        }
        for (i in 0 until length) {
            bb[i] = second[i]
        }
        fft(aa, false, resultSize)
        if (first === second) {
            System.arraycopy(aa, 0, bb, 0, resultSize)
        } else {
            fft(bb, false, resultSize)
        }
        for (i in 0 until resultSize) {
            aa[i] *= bb[i]
            aa[i] %= MOD
        }
        fft(aa, true, resultSize)
        for (i in result.indices) {
            result[i] = aa[i] % MOD
        }
    }

    private fun fft(array: LongArray, invert: Boolean, size: Int) {
        var j = 0
        for (i in 1 until size) {
            var bit = size shr 1
            while (j >= bit) {
                j -= bit
                bit = bit shr 1
            }
            j += bit
            if (i < j) {
                val temp = array[i]
                array[i] = array[j]
                array[j] = temp
            }
        }

        var len = 2
        while (len <= size) {
            var wlen = if (invert) reverseRoot else root
            var p = len
            while (p < rootPower) {
                wlen = wlen * wlen % MOD
                p = p shl 1
            }
            val half = len shr 1
            var i = 0
            while (i < size) {
                var w = 1L
                for (k in 0 until half) {
                    val u = array[i + k]
                    val v = array[i + k + half] * w % MOD
                    array[i + k] = if (u + v < MOD) u + v else u + v - MOD
                    array[i + k + half] = if (u - v >= 0) u - v else u - v + MOD
                    w = w * wlen % MOD
                }
                i += len
            }
            len = len shl 1
        }
        if (invert) {
            val reverseSize = reverse(size.toLong(), MOD)
            for (i in 0 until size) {
                array[i] = array[i] * reverseSize % MOD
            }
        }
    }
}
