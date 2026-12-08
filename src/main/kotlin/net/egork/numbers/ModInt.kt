package net.egork.numbers

/**
 * The modulus every [ModInt] operation works with, 998244353 unless a solution assigns another one
 * (`modulus = 1_000_000_007`) BEFORE creating any [ModInt]. Any value in 1..Int.MAX_VALUE is accepted;
 * division needs the divisor to be coprime with it.
 */
var modulus: Int = 998244353
    set(value) {
        require(value >= 1)
        field = value
        modulusReciprocal = (ULong.MAX_VALUE / value.toULong()).toLong()
    }

/** floor((2^64 - 1) / [modulus]), maintained by the setter of [modulus]; used for Barrett reduction. */
var modulusReciprocal: Long = (ULong.MAX_VALUE / 998244353UL).toLong()
    private set

/**
 * Residue modulo the library-wide [modulus], stored as an Int in [0, modulus). No allocation: on the JVM it is
 * a plain int. The primary constructor does NOT normalise, use [toModInt] for arbitrary numbers.
 * `+ - *` and unary minus are O(1) and branch-free; [inv], `/` are O(log modulus), [pow] is O(log exponent).
 * `Array<ModInt>` would box every element, use [ModIntArray] instead.
 */
@JvmInline
value class ModInt(val value: Int) {
    operator fun plus(other: ModInt): ModInt {
        val r = value + other.value - modulus
        return ModInt(r + ((r shr 31) and modulus))
    }

    operator fun minus(other: ModInt): ModInt {
        val r = value - other.value
        return ModInt(r + ((r shr 31) and modulus))
    }

    operator fun times(other: ModInt): ModInt {
        val m = modulus.toLong()
        val z = value.toLong() * other.value
        // Barrett: the estimated quotient is at most 1 too small, so the remainder is in [0, 2m)
        val r = z - Math.multiplyHigh(z, modulusReciprocal) * m - m
        return ModInt((r + ((r shr 63) and m)).toInt())
    }

    operator fun div(other: ModInt): ModInt = this * other.inv()

    operator fun unaryMinus(): ModInt {
        val r = -value
        return ModInt(r + ((r shr 31) and modulus))
    }

    operator fun plus(other: Int): ModInt = this + other.toModInt()

    operator fun plus(other: Long): ModInt = this + other.toModInt()

    operator fun minus(other: Int): ModInt = this - other.toModInt()

    operator fun minus(other: Long): ModInt = this - other.toModInt()

    operator fun times(other: Int): ModInt = this * other.toModInt()

    operator fun times(other: Long): ModInt = this * other.toModInt()

    operator fun div(other: Int): ModInt = this * other.toModInt().inv()

    operator fun div(other: Long): ModInt = this * other.toModInt().inv()

    /** this^exponent; a negative exponent means a power of the inverse. 0^0 = 1. */
    fun pow(exponent: Long): ModInt {
        if (exponent < 0) {
            // -(exponent + 1) cannot overflow, unlike -exponent
            val inverse = inv()
            return inverse.pow(-(exponent + 1)) * inverse
        }
        var result = ModInt(1 % modulus)
        var base = this
        var e = exponent
        while (e != 0L) {
            if ((e and 1) != 0L) {
                result *= base
            }
            base *= base
            e = e shr 1
        }
        return result
    }

    fun pow(exponent: Int): ModInt = pow(exponent.toLong())

    /** Multiplicative inverse by the extended Euclid algorithm; the modulus need not be prime. */
    fun inv(): ModInt {
        var a = value
        var b = modulus
        var u = 1
        var v = 0
        while (b != 0) {
            val q = a / b
            val na = a - q * b
            a = b
            b = na
            val nu = u - q * v
            u = v
            v = nu
        }
        if (a != 1) {
            throw ArithmeticException("$value is not invertible modulo $modulus")
        }
        return ModInt(u + ((u shr 31) and modulus))
    }

    val isZero: Boolean get() = value == 0

    override fun toString(): String = value.toString()

    companion object {
        val ZERO: ModInt = ModInt(0)

        /** Not valid when the modulus is 1 (use `1.toModInt()` there). */
        val ONE: ModInt = ModInt(1)
    }
}

/** Residue of this number, correct for negative numbers too. */
fun Int.toModInt(): ModInt {
    val r = this % modulus
    return ModInt(r + ((r shr 31) and modulus))
}

/** Residue of this number, correct for negative numbers too. */
fun Long.toModInt(): ModInt {
    val r = (this % modulus).toInt()
    return ModInt(r + ((r shr 31) and modulus))
}

/**
 * Array of [ModInt] backed by an `IntArray` ([data], residues in [0, modulus)), no boxing.
 * For a 2D table use `Array(n) { ModIntArray(m) }` and take the row out of the inner loop.
 */
@JvmInline
value class ModIntArray(val data: IntArray) {
    /** Array of [size] zeroes. */
    constructor(size: Int) : this(IntArray(size))

    val size: Int get() = data.size

    val indices: IntRange get() = data.indices

    operator fun get(index: Int): ModInt = ModInt(data[index])

    operator fun set(index: Int, value: ModInt) {
        data[index] = value.value
    }

    fun fill(value: ModInt) {
        data.fill(value.value)
    }

    /** Fills the half-open range [fromIndex, toIndex). */
    fun fill(value: ModInt, fromIndex: Int, toIndex: Int) {
        data.fill(value.value, fromIndex, toIndex)
    }

    fun copyOf(): ModIntArray = ModIntArray(data.copyOf())

    /** Copy truncated or padded with zeroes to [newSize]. */
    fun copyOf(newSize: Int): ModIntArray = ModIntArray(data.copyOf(newSize))

    fun copyOfRange(fromIndex: Int, toIndex: Int): ModIntArray = ModIntArray(data.copyOfRange(fromIndex, toIndex))

    fun sum(): ModInt {
        var result = ModInt(0)
        for (x in data) {
            result += ModInt(x)
        }
        return result
    }

    /** Elements separated by spaces. */
    override fun toString(): String = data.joinToString(" ")
}

/** Array of [size] elements, the i-th one is `init(i)`. */
inline fun ModIntArray(size: Int, init: (Int) -> ModInt): ModIntArray {
    val data = IntArray(size)
    for (i in 0 until size) {
        data[i] = init(i).value
    }
    return ModIntArray(data)
}

/** Residues of the elements (negative ones normalised). */
fun IntArray.toModIntArray(): ModIntArray {
    val data = IntArray(size)
    for (i in indices) {
        data[i] = this[i].toModInt().value
    }
    return ModIntArray(data)
}

/** Residues of the elements (negative ones normalised). */
fun LongArray.toModIntArray(): ModIntArray {
    val data = IntArray(size)
    for (i in indices) {
        data[i] = this[i].toModInt().value
    }
    return ModIntArray(data)
}
