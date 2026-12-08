package net.egork.numbers

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

object FastFourierTransform {
    fun fft(a: DoubleArray, b: DoubleArray, invert: Boolean) {
        val count = a.size
        var j = 0
        for (i in 1 until count) {
            var bit = count shr 1
            while (j >= bit) {
                j -= bit
                bit = bit shr 1
            }
            j += bit
            if (i < j) {
                var temp = a[i]
                a[i] = a[j]
                a[j] = temp
                temp = b[i]
                b[i] = b[j]
                b[j] = temp
            }
        }
        var len = 2
        while (len <= count) {
            val halfLen = len shr 1
            var angle = 2 * PI / len
            if (invert) {
                angle = -angle
            }
            val wLenA = cos(angle)
            val wLenB = sin(angle)
            var i = 0
            while (i < count) {
                var wA = 1.0
                var wB = 0.0
                for (k in 0 until halfLen) {
                    val uA = a[i + k]
                    val uB = b[i + k]
                    val vA = a[i + k + halfLen] * wA - b[i + k + halfLen] * wB
                    val vB = a[i + k + halfLen] * wB + b[i + k + halfLen] * wA
                    a[i + k] = uA + vA
                    b[i + k] = uB + vB
                    a[i + k + halfLen] = uA - vA
                    b[i + k + halfLen] = uB - vB
                    val nextWA = wA * wLenA - wB * wLenB
                    wB = wA * wLenB + wB * wLenA
                    wA = nextWA
                }
                i += len
            }
            len = len shl 1
        }
        if (invert) {
            for (i in 0 until count) {
                a[i] /= count
                b[i] /= count
            }
        }
    }

    fun multiply(a: LongArray, b: LongArray): LongArray {
        var resultSize = Integer.highestOneBit(max(a.size, b.size) - 1) shl 2
        resultSize = max(resultSize, 1)
        val aReal = DoubleArray(resultSize)
        val aImaginary = DoubleArray(resultSize)
        val bReal = DoubleArray(resultSize)
        val bImaginary = DoubleArray(resultSize)
        for (i in a.indices) {
            aReal[i] = a[i].toDouble()
        }
        for (i in b.indices) {
            bReal[i] = b[i].toDouble()
        }
        fft(aReal, aImaginary, false)
        if (a === b) {
            System.arraycopy(aReal, 0, bReal, 0, aReal.size)
            System.arraycopy(aImaginary, 0, bImaginary, 0, aImaginary.size)
        } else {
            fft(bReal, bImaginary, false)
        }
        for (i in 0 until resultSize) {
            val real = aReal[i] * bReal[i] - aImaginary[i] * bImaginary[i]
            aImaginary[i] = aImaginary[i] * bReal[i] + bImaginary[i] * aReal[i]
            aReal[i] = real
        }
        fft(aReal, aImaginary, true)
        val result = LongArray(resultSize)
        for (i in 0 until resultSize) {
            result[i] = Math.round(aReal[i])
        }
        return result
    }

    fun multiply(a: IntArray, b: IntArray, aLength: Int, bLength: Int): LongArray {
        var resultSize = Integer.highestOneBit(max(aLength, bLength) - 1) shl 2
        resultSize = max(resultSize, 1)
        val aReal = DoubleArray(resultSize)
        val aImaginary = DoubleArray(resultSize)
        val bReal = DoubleArray(resultSize)
        val bImaginary = DoubleArray(resultSize)
        for (i in 0 until aLength) {
            aReal[i] = a[i].toDouble()
        }
        for (i in 0 until bLength) {
            bReal[i] = b[i].toDouble()
        }
        fft(aReal, aImaginary, false)
        if (a === b && aLength == bLength) {
            System.arraycopy(aReal, 0, bReal, 0, aReal.size)
            System.arraycopy(aImaginary, 0, bImaginary, 0, aImaginary.size)
        } else {
            fft(bReal, bImaginary, false)
        }
        for (i in 0 until resultSize) {
            val real = aReal[i] * bReal[i] - aImaginary[i] * bImaginary[i]
            aImaginary[i] = aImaginary[i] * bReal[i] + bImaginary[i] * aReal[i]
            aReal[i] = real
        }
        fft(aReal, aImaginary, true)
        val result = LongArray(resultSize)
        for (i in 0 until resultSize) {
            result[i] = Math.round(aReal[i])
        }
        return result
    }

    fun multiply(a: IntArray, b: IntArray): LongArray = multiply(a, b, a.size, b.size)
}
