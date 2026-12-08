package net.egork.numbers

import java.util.Objects
import kotlin.math.max
import kotlin.math.min

class LongInteger : Cloneable, Comparable<LongInteger> {
    private var length: Int
    private var digits: IntArray
    private var sign: Int

    private constructor(length: Int, digits: IntArray, sign: Int) {
        this.length = length
        this.digits = digits
        this.sign = sign
    }

    constructor(s: String) {
        if (s.isEmpty()) {
            throw NumberFormatException()
        }
        var from = 0
        var to = s.length
        if (s[0] == '-') {
            sign = -1
            from = 1
        } else {
            sign = 1
            if (s[0] == '+') {
                from = 1
            }
        }
        if (from == to) {
            throw NumberFormatException()
        }
        length = (to - from + 2) / 3
        digits = IntArray(length)
        for (i in 0 until length) {
            val start = max(to - 3, from)
            for (j in start until to) {
                digits[i] *= 10
                val c = s[j]
                if (!Character.isDigit(c)) {
                    throw NumberFormatException()
                }
                digits[i] += c - '0'
            }
            to = start
        }
        if (length == 1 && digits[0] == 0) {
            sign = 0
        }
    }

    fun multiply(number: Long): LongInteger {
        val result = clone()
        result.multiplyBy(number)
        return result
    }

    fun multiplyBy(number: Long) {
        var add = 0L
        for (i in 0 until length) {
            add += number * digits[i]
            digits[i] = (add % MOD).toInt()
            add /= MOD
        }
        while (add != 0L) {
            ensureLength(length + 1)
            digits[length++] = (add % MOD).toInt()
            add /= MOD
        }
    }

    fun multiply(number: LongInteger): LongInteger {
        return if (min(length, number.length) <= MULTIPLY_THRESHOLD) {
            straightforwardMultiply(this, number)
        } else {
            fftMultiply(this, number)
        }
    }

    private fun ensureLength(length: Int) {
        if (digits.size < length) {
            digits = digits.copyOf(max(2 * digits.size, length))
        }
    }

    public override fun clone(): LongInteger = LongInteger(length, digits.clone(), sign)

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is LongInteger) {
            return false
        }
        return length == other.length && sign == other.sign && digitsEqual(digits, other.digits, length)
    }

    override fun hashCode(): Int {
        var result = Objects.hash(length, sign)
        result = 31 * result + digitsHash(digits, length)
        return result
    }

    override fun toString(): String {
        val result = StringBuilder()
        if (sign < 0) {
            result.append('-')
        }
        result.append(digits[length - 1])
        for (i in length - 2 downTo 0) {
            val current = digits[i]
            if (current < 100) {
                result.append('0')
                if (current < 10) {
                    result.append('0')
                }
            }
            result.append(current)
        }
        return result.toString()
    }

    fun power(exponent: Int): LongInteger {
        if (exponent == 0) {
            return ONE
        }
        if ((exponent and 1) == 0) {
            return power(exponent shr 1).square()
        }
        return power(exponent - 1).multiply(this)
    }

    fun square(): LongInteger = multiply(this)

    override fun compareTo(other: LongInteger): Int = compare(this, other)

    companion object {
        private const val MOD = 1000
        private const val MULTIPLY_THRESHOLD = 50

        val ZERO = LongInteger("0")
        val ONE = LongInteger("1")

        private fun fftMultiply(a: LongInteger, b: LongInteger): LongInteger {
            val result = FastFourierTransform.multiply(a.digits, b.digits, a.length, b.length)
            var add = 0L
            val product = LongInteger(0, IntArray(result.size), a.sign * b.sign)
            for (i in result.indices) {
                add += result[i]
                if (add != 0L) {
                    product.length = i + 1
                }
                product.digits[i] = (add % MOD).toInt()
                add /= MOD
            }
            while (add > 0) {
                product.ensureLength(product.length + 1)
                product.digits[product.length++] = (add % MOD).toInt()
                add /= MOD
            }
            return product
        }

        private fun straightforwardMultiply(a: LongInteger, b: LongInteger): LongInteger {
            if (a.sign == 0 || b.sign == 0) {
                return ZERO
            }
            val product = LongInteger(a.length + b.length - 1, IntArray(a.length + b.length), a.sign * b.sign)
            var add = 0L
            for (i in 0 until a.length + b.length - 1) {
                var j = max(0, i - b.length + 1)
                while (j < a.length && j <= i) {
                    add += a.digits[j] * b.digits[i - j]
                    j++
                }
                product.digits[i] = (add % MOD).toInt()
                add /= MOD
            }
            while (add > 0) {
                product.ensureLength(product.length + 1)
                product.digits[product.length++] = (add % MOD).toInt()
                add /= MOD
            }
            return product
        }

        fun absCompare(a: LongInteger, b: LongInteger): Int {
            if (a.length != b.length) {
                return a.length.compareTo(b.length)
            }
            for (i in a.length - 1 downTo 0) {
                if (a.digits[i] != b.digits[i]) {
                    return a.digits[i].compareTo(b.digits[i])
                }
            }
            return 0
        }

        fun compare(a: LongInteger, b: LongInteger): Int {
            if (a.sign != b.sign) {
                return a.sign.compareTo(b.sign)
            }
            return absCompare(a, b)
        }

        private fun digitsEqual(a: IntArray, b: IntArray, length: Int): Boolean {
            for (i in 0 until length) {
                if (a[i] != b[i]) {
                    return false
                }
            }
            return true
        }

        private fun digitsHash(digits: IntArray, length: Int): Int {
            var result = 1
            for (i in 0 until length) {
                result = 31 * result + digits[i]
            }
            return result
        }
    }
}
