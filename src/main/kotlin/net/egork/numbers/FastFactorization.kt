package net.egork.numbers

import net.egork.generated.collections.pair.LongIntPair

/**
 * Montgomery multiplication modulo an odd [n], 3 <= n < 2^63: products of two Longs modulo n without overflow
 * and without division. Numbers are kept in Montgomery form (x * 2^64 mod n): convert with [toMont] / [fromMont],
 * then [mul], [add], [sub], [pow] work on that form. All O(1) except [pow] (O(log exponent)).
 */
class Montgomery64(val n: Long) {
    private val inverse: Long
    private val square: Long

    /** Montgomery form of 1. */
    val one: Long

    init {
        var inv = n
        for (i in 0 until 6) {
            inv *= 2 - n * inv
        }
        inverse = inv
        one = ((ULong.MAX_VALUE % n.toULong()).toLong() + 1) % n
        var r = one
        for (i in 0 until 64) {
            r = add(r, r)
        }
        square = r
    }

    fun mul(a: Long, b: Long): Long {
        val m = a * b * inverse
        val r = Math.multiplyHigh(a, b) - Math.multiplyHigh(m, n) - ((m shr 63) and n)
        return r + ((r shr 63) and n)
    }

    fun add(a: Long, b: Long): Long {
        val r = a + b - n
        return r + ((r shr 63) and n)
    }

    fun sub(a: Long, b: Long): Long {
        val r = a - b
        return r + ((r shr 63) and n)
    }

    /** Montgomery form of [a], which must be in [0, n). */
    fun toMont(a: Long): Long = mul(a, square)

    fun fromMont(a: Long): Long = mul(a, 1)

    /** [base] (in Montgomery form) to the power [exponent] >= 0, in Montgomery form. */
    fun pow(base: Long, exponent: Long): Long {
        var result = one
        var b = base
        var e = exponent
        while (e != 0L) {
            if ((e and 1) != 0L) {
                result = mul(result, b)
            }
            b = mul(b, b)
            e = e ushr 1
        }
        return result
    }
}

/** a * b mod m for 0 <= a, b < m, any m in 1..Long.MAX_VALUE; no overflow. O(1) for odd m, O(64) for even m. */
fun multiplyMod(a: Long, b: Long, m: Long): Long {
    if (m <= Int.MAX_VALUE) {
        return a * b % m
    }
    if ((m and 1) == 1L) {
        val mont = Montgomery64(m)
        return mont.mul(mont.toMont(a), b)
    }
    var result = 0L
    var x = a
    var y = b
    while (y != 0L) {
        if ((y and 1) != 0L) {
            result += x - m
            result += (result shr 63) and m
        }
        x += x - m
        x += (x shr 63) and m
        y = y shr 1
    }
    return result
}

/** base^exponent mod m for any m in 1..Long.MAX_VALUE, exponent >= 0; no overflow (unlike `power`). */
fun powerMod(base: Long, exponent: Long, m: Long): Long {
    var b = base % m
    if (b < 0) {
        b += m
    }
    if (m > Int.MAX_VALUE && (m and 1) == 1L) {
        val mont = Montgomery64(m)
        return mont.fromMont(mont.pow(mont.toMont(b), exponent))
    }
    var result = 1 % m
    var e = exponent
    while (e != 0L) {
        if ((e and 1) != 0L) {
            result = multiplyMod(result, b, m)
        }
        b = multiplyMod(b, b, m)
        e = e shr 1
    }
    return result
}

private val MILLER_RABIN_BASES = longArrayOf(2, 325, 9375, 28178, 450775, 9780504, 1795265022)

/**
 * Deterministic Miller-Rabin primality test, correct for every Long (numbers below 2 are not prime).
 * O(log n) multiplications per each of at most 7 bases.
 */
fun isPrimeFast(n: Long): Boolean {
    if (n < 2) {
        return false
    }
    if (n < 4) {
        return true
    }
    if ((n and 1) == 0L || n % 3 == 0L) {
        return false
    }
    if (n < 25) {
        return true
    }
    val mont = Montgomery64(n)
    val one = mont.one
    val minusOne = n - one
    val s = (n - 1).countTrailingZeroBits()
    val d = (n - 1) shr s
    for (base in MILLER_RABIN_BASES) {
        val a = base % n
        if (a == 0L) {
            continue
        }
        var x = mont.pow(mont.toMont(a), d)
        if (x == one || x == minusOne) {
            continue
        }
        var composite = true
        for (i in 1 until s) {
            x = mont.mul(x, x)
            if (x == minusOne) {
                composite = false
                break
            }
        }
        if (composite) {
            return false
        }
    }
    return true
}

// one attempt of Pollard rho (Brent's variant, batched gcd); returns n when it fails
private fun pollardBrent(n: Long, x0: Long, c0: Long): Long {
    val mont = Montgomery64(n)
    val c = mont.toMont(c0)
    var x = mont.toMont(x0)
    var y = x
    var ys = x
    var q = mont.one
    var g = 1L
    var l = 1
    while (g == 1L) {
        y = x
        for (i in 0 until l) {
            x = mont.add(mont.mul(x, x), c)
        }
        var k = 0
        while (k < l && g == 1L) {
            ys = x
            for (i in 0 until minOf(256, l - k)) {
                x = mont.add(mont.mul(x, x), c)
                q = mont.mul(q, mont.sub(y, x))
            }
            g = gcd(q, n)
            k += 256
        }
        l *= 2
    }
    if (g == n) {
        do {
            ys = mont.add(mont.mul(ys, ys), c)
            g = gcd(mont.sub(y, ys), n)
        } while (g == 1L)
    }
    return g
}

/**
 * Some divisor d of n >= 1 with 1 < d < n if n is composite (2 for even n > 2), n itself if n is prime or 1.
 * Pollard rho, expected O(n^(1/4)) multiplications.
 */
fun findDivisor(n: Long): Long {
    if (n == 1L) {
        return 1
    }
    if ((n and 1) == 0L) {
        return 2
    }
    if (isPrimeFast(n)) {
        return n
    }
    var attempt = 1L
    while (true) {
        val result = pollardBrent(n, (attempt * 0x9E3779B97F4A7C15uL.toLong() ushr 1) % n, attempt % n)
        if (result != n) {
            return result
        }
        attempt++
    }
}

/**
 * All prime factors of n >= 1 with multiplicity, sorted increasingly (empty for 1), for any Long.
 * Trial division by small primes, then Pollard rho: expected O(n^(1/4)) multiplications.
 */
fun primeFactors(n: Long): LongArray {
    require(n >= 1)
    val result = LongArray(63)
    var size = 0
    var rem = n
    var p = 2L
    while (p < 100 && p * p <= rem) {
        while (rem % p == 0L) {
            result[size++] = p
            rem /= p
        }
        p++
    }
    if (rem != 1L) {
        // stack of numbers still to split
        val stack = LongArray(64)
        var top = 0
        stack[top++] = rem
        while (top > 0) {
            val current = stack[--top]
            val d = findDivisor(current)
            if (d == current) {
                result[size++] = current
            } else {
                stack[top++] = d
                stack[top++] = current / d
            }
        }
    }
    val factors = result.copyOf(size)
    factors.sort()
    return factors
}

/**
 * Factorization of n >= 1 as (prime, exponent) pairs sorted by prime, same format as `factorize` but fast for
 * any Long (Pollard rho, expected O(n^(1/4))).
 */
fun factorizeFast(n: Long): MutableList<LongIntPair> {
    val factors = primeFactors(n)
    val result = ArrayList<LongIntPair>()
    var i = 0
    while (i < factors.size) {
        var j = i
        while (j < factors.size && factors[j] == factors[i]) {
            j++
        }
        result.add(LongIntPair.makePair(factors[i], j - i))
        i = j
    }
    return result
}

/** All divisors of n >= 1 sorted increasingly, via [primeFactors]. O(n^(1/4) + d log d) for d divisors. */
fun getDivisorsFast(n: Long): LongArray {
    val factors = primeFactors(n)
    var count = 1
    var i = 0
    while (i < factors.size) {
        var j = i
        while (j < factors.size && factors[j] == factors[i]) {
            j++
        }
        count *= j - i + 1
        i = j
    }
    val result = LongArray(count)
    result[0] = 1
    var size = 1
    i = 0
    while (i < factors.size) {
        var j = i
        val block = size
        while (j < factors.size && factors[j] == factors[i]) {
            for (k in size - block until size) {
                result[k + block] = result[k] * factors[i]
            }
            size += block
            j++
        }
        i = j
    }
    result.sort()
    return result
}
