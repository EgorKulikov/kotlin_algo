package net.egork.numbers

/**
 * Number theoretic transform modulo a prime [mod] (3 <= mod < 2^31). Products of up to [maxLength] coefficients
 * (a power of two dividing mod - 1) can be computed. Twiddle tables are kept between calls, so reuse the instance
 * ([NumberTheoreticTransform.of] caches one per modulus). Usually [convolution] is all a solution needs.
 */
class NumberTheoreticTransform(val mod: Int) {
    /** Largest supported transform length: the largest power of two dividing mod - 1. */
    val maxLength: Int = Integer.lowestOneBit(mod - 1)
    private val negInverse: Int
    private val montgomerySquare: Int
    private val generator: Int
    private var roots: IntArray = IntArray(0)
    private var inverseRoots: IntArray = IntArray(0)

    init {
        var inverse = mod
        for (i in 0 until 5) {
            inverse *= 2 - mod * inverse
        }
        negInverse = inverse
        val r = (1L shl 32) % mod
        montgomerySquare = (r * r % mod).toInt()
        var g = 2
        while (true) {
            var good = true
            var rem = mod - 1
            var p = 2
            while (p.toLong() * p <= rem) {
                if (rem % p == 0) {
                    if (power(g.toLong(), ((mod - 1) / p).toLong(), mod.toLong()) == 1L) {
                        good = false
                    }
                    while (rem % p == 0) {
                        rem /= p
                    }
                }
                p++
            }
            if (rem > 1 && power(g.toLong(), ((mod - 1) / rem).toLong(), mod.toLong()) == 1L) {
                good = false
            }
            if (good) {
                break
            }
            g++
        }
        generator = g
    }

    // a * b / 2^32 mod `mod` for a, b in [0, mod)
    private fun mul(a: Int, b: Int): Int {
        val t = a.toLong() * b
        val r = ((t - (t.toInt() * negInverse).toLong() * mod) shr 32).toInt()
        return r + ((r shr 31) and mod)
    }

    private fun ensureRoots(n: Int) {
        if (roots.size >= n) {
            return
        }
        val direct = IntArray(n)
        val inverse = IntArray(n)
        val one = mul(1, montgomerySquare)
        var half = 1
        while (half < n) {
            val w = power(generator.toLong(), ((mod - 1) / (2 * half)).toLong(), mod.toLong())
            val wMont = mul(w.toInt(), montgomerySquare)
            val wInvMont = mul(power(w, (mod - 2).toLong(), mod.toLong()).toInt(), montgomerySquare)
            direct[half] = one
            inverse[half] = one
            for (k in 1 until half) {
                direct[half + k] = mul(direct[half + k - 1], wMont)
                inverse[half + k] = mul(inverse[half + k - 1], wInvMont)
            }
            half = half shl 1
        }
        roots = direct
        inverseRoots = inverse
    }

    /**
     * In-place forward transform of the first [n] elements ([n] a power of two, values in [0, mod)); the output
     * is in bit-reversed order, which is what [inverseTransform] expects. O(n log n).
     */
    fun transform(a: IntArray, n: Int) {
        ensureRoots(n)
        val rt = roots
        val mod = mod
        var len = n
        while (len >= 2) {
            val half = len shr 1
            var i = 0
            while (i < n) {
                for (k in i until i + half) {
                    val u = a[k]
                    val v = a[k + half]
                    val s = u + v - mod
                    a[k] = s + ((s shr 31) and mod)
                    val d = u - v
                    a[k + half] = mul(d + ((d shr 31) and mod), rt[half + k - i])
                }
                i += len
            }
            len = half
        }
    }

    /**
     * Inverse of [transform] WITHOUT the division by [n]: afterwards every element is n times the original.
     */
    fun inverseTransform(a: IntArray, n: Int) {
        ensureRoots(n)
        val rt = inverseRoots
        val mod = mod
        var len = 2
        while (len <= n) {
            val half = len shr 1
            var i = 0
            while (i < n) {
                for (k in i until i + half) {
                    val u = a[k]
                    val v = mul(a[k + half], rt[half + k - i])
                    val s = u + v - mod
                    a[k] = s + ((s shr 31) and mod)
                    val d = u - v
                    a[k + half] = d + ((d shr 31) and mod)
                }
                i += len
            }
            len = len shl 1
        }
    }

    /**
     * Product of the polynomials [a] and [b] (coefficients in [0, mod)): `result[k] = sum a[i] * b[k - i]`,
     * length `a.size + b.size - 1` (empty if either is empty), which must not exceed [maxLength].
     * O(n log n); the arguments are not modified.
     */
    fun multiply(a: IntArray, b: IntArray): IntArray {
        if (a.isEmpty() || b.isEmpty()) {
            return IntArray(0)
        }
        val length = a.size + b.size - 1
        var n = 1
        while (n < length) {
            n = n shl 1
        }
        require(n <= maxLength) { "result is too long for NTT modulo $mod" }
        val fa = a.copyOf(n)
        transform(fa, n)
        if (a === b) {
            for (i in 0 until n) {
                fa[i] = mul(fa[i], fa[i])
            }
        } else {
            val fb = b.copyOf(n)
            transform(fb, n)
            for (i in 0 until n) {
                fa[i] = mul(fa[i], fb[i])
            }
        }
        inverseTransform(fa, n)
        // undoes the division by 2^32 of the pointwise product and divides by n
        val scale = mul(mul(mod - (mod - 1) / n, montgomerySquare), montgomerySquare)
        val result = IntArray(length)
        for (i in 0 until length) {
            result[i] = mul(fa[i], scale)
        }
        return result
    }

    companion object {
        private val cache = HashMap<Int, NumberTheoreticTransform?>()

        /**
         * Cached transform for [mod], or null if [mod] is not an odd prime. The first call for a modulus costs
         * O(sqrt(mod)).
         */
        fun of(mod: Int): NumberTheoreticTransform? {
            if (cache.containsKey(mod)) {
                return cache[mod]
            }
            var prime = mod >= 3 && mod % 2 == 1
            var i = 3
            while (prime && i.toLong() * i <= mod) {
                if (mod % i == 0) {
                    prime = false
                }
                i += 2
            }
            val result = if (prime) NumberTheoreticTransform(mod) else null
            cache[mod] = result
            return result
        }
    }
}

private fun convolutionNaive(a: IntArray, b: IntArray, mod: Int): IntArray {
    val result = IntArray(a.size + b.size - 1)
    val m = mod.toLong()
    // subtracting m * m whenever possible keeps the accumulator in [0, m * m)
    val mm = m * m
    for (k in result.indices) {
        var sum = 0L
        for (i in maxOf(0, k - b.size + 1)..minOf(k, a.size - 1)) {
            sum += a[i].toLong() * b[k - i] - mm
            sum += (sum shr 63) and mm
        }
        result[k] = (sum % m).toInt()
    }
    return result
}

// residues of a modulo p; a is returned itself when its elements are known to be below p already
private fun convolutionReduce(a: IntArray, bound: Int, p: Int): IntArray {
    if (bound <= p) {
        return a
    }
    val result = IntArray(a.size)
    for (i in a.indices) {
        result[i] = a[i] % p
    }
    return result
}

private const val CONVOLUTION_P1 = 998244353
private const val CONVOLUTION_P2 = 167772161
private const val CONVOLUTION_P3 = 469762049

// a, b: non-empty, elements in [0, mod)
private fun convolutionNormalized(a: IntArray, b: IntArray, mod: Int): IntArray {
    if (minOf(a.size, b.size) <= 40) {
        return convolutionNaive(a, b, mod)
    }
    val length = a.size + b.size - 1
    val direct = NumberTheoreticTransform.of(mod)
    if (direct != null && direct.maxLength >= length) {
        return direct.multiply(a, b)
    }
    val p1 = CONVOLUTION_P1
    val p2 = CONVOLUTION_P2
    val p3 = CONVOLUTION_P3
    val same = a === b
    val a1 = convolutionReduce(a, mod, p1)
    val r1 = NumberTheoreticTransform.of(p1)!!.multiply(a1, if (same) a1 else convolutionReduce(b, mod, p1))
    val a2 = convolutionReduce(a, mod, p2)
    val r2 = NumberTheoreticTransform.of(p2)!!.multiply(a2, if (same) a2 else convolutionReduce(b, mod, p2))
    val a3 = convolutionReduce(a, mod, p3)
    val r3 = NumberTheoreticTransform.of(p3)!!.multiply(a3, if (same) a3 else convolutionReduce(b, mod, p3))
    val inv12 = power(p1.toLong(), (p2 - 2).toLong(), p2.toLong())
    val inv13 = power(p1.toLong(), (p3 - 2).toLong(), p3.toLong())
    val inv23 = power(p2.toLong(), (p3 - 2).toLong(), p3.toLong())
    val p1Mod = p1.toLong() % mod
    val p12Mod = p1.toLong() * p2 % mod
    val result = IntArray(length)
    for (i in 0 until length) {
        // Garner: value = x1 + x2 * p1 + x3 * p1 * p2
        val x1 = r1[i].toLong()
        val x2 = (r2[i] - x1 % p2 + p2) * inv12 % p2
        val x3 = ((r3[i] - x1 % p3 + p3) * inv13 % p3 - x2 + p3) * inv23 % p3
        result[i] = ((x1 + x2 * p1Mod + x3 * p12Mod % mod) % mod).toInt()
    }
    return result
}

/**
 * Polynomial product modulo the current [modulus]: `result[k] = sum a[i] * b[k - i]`, size
 * `a.size + b.size - 1` (empty if either argument is empty). Works for ANY modulus: a single NTT when the
 * modulus is an NTT-friendly prime (998244353, ...), three NTTs and CRT otherwise (1000000007, composite, ...).
 * O(n log n), result length up to 2^23. Passing the same array twice squares with one transform less.
 */
fun convolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    if (a.size == 0 || b.size == 0) {
        return ModIntArray(0)
    }
    return ModIntArray(convolutionNormalized(a.data, b.data, modulus))
}

private fun convolutionNormalize(a: IntArray, mod: Int): IntArray {
    val result = IntArray(a.size)
    for (i in a.indices) {
        val r = a[i] % mod
        result[i] = r + ((r shr 31) and mod)
    }
    return result
}

private fun convolutionNormalize(a: LongArray, mod: Int): IntArray {
    val result = IntArray(a.size)
    for (i in a.indices) {
        val r = (a[i] % mod).toInt()
        result[i] = r + ((r shr 31) and mod)
    }
    return result
}

/**
 * Polynomial product modulo [mod] (any 1 <= mod < 2^31, prime or not; the library-wide `modulus` is not used):
 * `result[k] = sum a[i] * b[k - i] mod mod` in [0, mod), size `a.size + b.size - 1` (empty if either argument
 * is empty). Elements of [a] and [b] may be any Ints, negative included. O(n log n), result length up to 2^23.
 */
fun convolution(a: IntArray, b: IntArray, mod: Int): IntArray {
    if (a.isEmpty() || b.isEmpty()) {
        return IntArray(0)
    }
    val na = convolutionNormalize(a, mod)
    return convolutionNormalized(na, if (a === b) na else convolutionNormalize(b, mod), mod)
}

/**
 * Polynomial product modulo [mod] (any 1 <= mod < 2^31, prime or not): `result[k] = sum a[i] * b[k - i] mod mod`
 * in [0, mod), size `a.size + b.size - 1` (empty if either argument is empty). Elements of [a] and [b] may be
 * any Longs, negative included. O(n log n), result length up to 2^23.
 */
fun convolution(a: LongArray, b: LongArray, mod: Long): LongArray {
    require(mod >= 1 && mod <= Int.MAX_VALUE)
    if (a.isEmpty() || b.isEmpty()) {
        return LongArray(0)
    }
    val na = convolutionNormalize(a, mod.toInt())
    val product = convolutionNormalized(na, if (a === b) na else convolutionNormalize(b, mod.toInt()), mod.toInt())
    val result = LongArray(product.size)
    for (i in product.indices) {
        result[i] = product[i].toLong()
    }
    return result
}

/**
 * Exact polynomial product without a modulus: `result[k] = sum a[i] * b[k - i]`, size `a.size + b.size - 1`
 * (empty if either argument is empty). Correct whenever every true result fits in a Long (inputs may be negative
 * and as large as that allows), unlike the floating point `FastFourierTransform`. Three NTTs, O(n log n),
 * result length up to 2^23.
 */
fun convolutionExact(a: LongArray, b: LongArray): LongArray {
    if (a.isEmpty() || b.isEmpty()) {
        return LongArray(0)
    }
    val length = a.size + b.size - 1
    val result = LongArray(length)
    if (minOf(a.size, b.size) <= 40) {
        for (i in a.indices) {
            val x = a[i]
            for (j in b.indices) {
                result[i + j] += x * b[j]
            }
        }
        return result
    }
    val p1 = CONVOLUTION_P1
    val p2 = CONVOLUTION_P2
    val p3 = CONVOLUTION_P3
    val same = a === b
    val a1 = convolutionNormalize(a, p1)
    val r1 = NumberTheoreticTransform.of(p1)!!.multiply(a1, if (same) a1 else convolutionNormalize(b, p1))
    val a2 = convolutionNormalize(a, p2)
    val r2 = NumberTheoreticTransform.of(p2)!!.multiply(a2, if (same) a2 else convolutionNormalize(b, p2))
    val a3 = convolutionNormalize(a, p3)
    val r3 = NumberTheoreticTransform.of(p3)!!.multiply(a3, if (same) a3 else convolutionNormalize(b, p3))
    val inv12 = power(p1.toLong(), (p2 - 2).toLong(), p2.toLong())
    val inv13 = power(p1.toLong(), (p3 - 2).toLong(), p3.toLong())
    val inv23 = power(p2.toLong(), (p3 - 2).toLong(), p3.toLong())
    val p12 = p1.toLong() * p2
    // p1 * p2 * p3 modulo 2^64
    val whole = p12 * p3
    for (i in 0 until length) {
        val x1 = r1[i].toLong()
        val x2 = (r2[i] - x1 % p2 + p2) * inv12 % p2
        val x3 = ((r3[i] - x1 % p3 + p3) * inv13 % p3 - x2 + p3) * inv23 % p3
        // modulo p1 * p2 * p3 the value is x1 + x2 * p1 + x3 * p1 * p2; a negative answer has the top digit near p3
        var value = x1 + x2 * p1 + x3 * p12
        if (x3 > p3 / 2) {
            value -= whole
        }
        result[i] = value
    }
    return result
}
