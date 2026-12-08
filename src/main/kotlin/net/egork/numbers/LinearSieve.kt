package net.egork.numbers

/**
 * Linear sieve of the numbers 0 until [upTo] (exclusive, like `generatePrimes`). O(upTo) time and memory.
 * [primes] lists the primes increasingly, `smallestPrimeFactor[x]` is the least prime dividing x
 * (0 for x = 0, 1 for x = 1). The other tables are built on request, each in O(upTo).
 */
class LinearSieve(upTo: Int) {
    val smallestPrimeFactor: IntArray = IntArray(upTo)
    val primes: IntArray

    init {
        val spf = smallestPrimeFactor
        var list = IntArray(if (upTo < 64) 64 else (1.26 * upTo / Math.log(upTo.toDouble())).toInt() + 16)
        var count = 0
        if (upTo > 1) {
            spf[1] = 1
        }
        for (i in 2 until upTo) {
            if (spf[i] == 0) {
                spf[i] = i
                if (count == list.size) {
                    list = list.copyOf(2 * count)
                }
                list[count++] = i
            }
            val limit = minOf(spf[i], (upTo - 1) / i)
            var j = 0
            while (j < count) {
                val p = list[j]
                if (p > limit) {
                    break
                }
                spf[i * p] = p
                j++
            }
        }
        primes = list.copyOf(count)
    }

    fun isPrime(x: Int): Boolean = x >= 2 && smallestPrimeFactor[x] == x

    /** Euler's totient: `result[x]` = count of 1 <= y <= x coprime with x (`result[0] = 0`). */
    fun phi(): IntArray {
        val spf = smallestPrimeFactor
        val result = IntArray(spf.size)
        if (result.size > 1) {
            result[1] = 1
        }
        for (i in 2 until result.size) {
            val p = spf[i]
            val j = i / p
            result[i] = if (spf[j] == p) result[j] * p else result[j] * (p - 1)
        }
        return result
    }

    /** Moebius function: 0 if x has a square factor, else (-1)^(number of prime factors) (`result[0] = 0`). */
    fun mobius(): IntArray {
        val spf = smallestPrimeFactor
        val result = IntArray(spf.size)
        if (result.size > 1) {
            result[1] = 1
        }
        for (i in 2 until result.size) {
            val p = spf[i]
            val j = i / p
            result[i] = if (spf[j] == p) 0 else -result[j]
        }
        return result
    }

    /** `result[x]` = number of divisors of x (`result[0] = 0`). */
    fun divisorCount(): IntArray {
        val spf = smallestPrimeFactor
        val result = IntArray(spf.size)
        // exponent of the smallest prime factor
        val exponent = IntArray(spf.size)
        if (result.size > 1) {
            result[1] = 1
        }
        for (i in 2 until result.size) {
            val p = spf[i]
            val j = i / p
            if (spf[j] == p) {
                exponent[i] = exponent[j] + 1
                result[i] = result[j] / (exponent[j] + 1) * (exponent[i] + 1)
            } else {
                exponent[i] = 1
                result[i] = result[j] * 2
            }
        }
        return result
    }

    /** Prime factors of 1 <= x < upTo with multiplicity, increasing (empty for 1). O(log x). */
    fun primeFactors(x: Int): IntArray {
        val spf = smallestPrimeFactor
        var count = 0
        var rem = x
        while (rem > 1) {
            rem /= spf[rem]
            count++
        }
        val result = IntArray(count)
        rem = x
        for (i in 0 until count) {
            result[i] = spf[rem]
            rem /= spf[rem]
        }
        return result
    }

    /** All divisors of 1 <= x < upTo, NOT sorted. O(number of divisors). */
    fun divisors(x: Int): IntArray {
        val spf = smallestPrimeFactor
        var count = 1
        var rem = x
        while (rem > 1) {
            val p = spf[rem]
            var e = 0
            while (rem % p == 0) {
                rem /= p
                e++
            }
            count *= e + 1
        }
        val result = IntArray(count)
        result[0] = 1
        var size = 1
        rem = x
        while (rem > 1) {
            val p = spf[rem]
            val block = size
            while (rem % p == 0) {
                rem /= p
                for (k in size - block until size) {
                    result[k + block] = result[k] * p
                }
                size += block
            }
        }
        return result
    }
}
