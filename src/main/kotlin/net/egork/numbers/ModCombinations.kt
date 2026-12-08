package net.egork.numbers

/**
 * Factorials and inverse factorials of 0 until [length] modulo the current [modulus], which must be a prime
 * not smaller than [length]. Construction is O(length), every query O(1). Arguments of the queries must be
 * smaller than [length] (for [catalan]: 2n < length, for [cWithRep]: n + k - 1 < length).
 */
class ModCombinations(length: Int) {
    private val factorials: IntArray = modFactorials(length).data
    private val inverseFactorials: IntArray = IntArray(length)

    init {
        if (length > 0) {
            var current = ModInt(factorials[length - 1]).inv()
            for (i in length - 1 downTo 0) {
                inverseFactorials[i] = current.value
                current *= ModInt(i)
            }
        }
    }

    /** n! */
    fun fact(n: Int): ModInt = ModInt(factorials[n])

    /** 1 / n! */
    fun invFact(n: Int): ModInt = ModInt(inverseFactorials[n])

    /** 1 / n, for n >= 1 */
    fun inv(n: Int): ModInt = ModInt(inverseFactorials[n]) * ModInt(factorials[n - 1])

    /** Binomial coefficient: ways to choose k of n items; 0 unless 0 <= k <= n. */
    fun c(n: Int, k: Int): ModInt {
        if (k < 0 || k > n) {
            return ModInt(0)
        }
        return ModInt(factorials[n]) * ModInt(inverseFactorials[k]) * ModInt(inverseFactorials[n - k])
    }

    /** 1 / c(n, k), for 0 <= k <= n */
    fun cInv(n: Int, k: Int): ModInt =
        ModInt(inverseFactorials[n]) * ModInt(factorials[k]) * ModInt(factorials[n - k])

    /** Arrangements: ordered choices of k of n items, n! / (n - k)!; 0 unless 0 <= k <= n. */
    fun a(n: Int, k: Int): ModInt {
        if (k < 0 || k > n) {
            return ModInt(0)
        }
        return ModInt(factorials[n]) * ModInt(inverseFactorials[n - k])
    }

    /** Multisets of size k of n kinds of items: c(n + k - 1, k); 1 for n == k == 0. */
    fun cWithRep(n: Int, k: Int): ModInt {
        if (k == 0) {
            return ModInt(1 % modulus)
        }
        return c(n + k - 1, k)
    }

    /** n-th Catalan number c(2n, n) / (n + 1): 1, 1, 2, 5, 14, ... */
    fun catalan(n: Int): ModInt = c(2 * n, n) - c(2 * n, n + 1)
}

/** `result[i] = i!` for i in 0 until [length], modulo the current [modulus]. O(length). */
fun modFactorials(length: Int): ModIntArray {
    val result = IntArray(length)
    var current = ModInt(1 % modulus)
    for (i in 0 until length) {
        if (i != 0) {
            current *= i.toModInt()
        }
        result[i] = current.value
    }
    return ModIntArray(result)
}

/** `result[i] = 1 / i!` for i in 0 until [length]; the [modulus] must be a prime >= [length]. O(length). */
fun modInverseFactorials(length: Int): ModIntArray {
    val result = modInverses(length)
    if (length > 0) {
        result[0] = ModInt(1 % modulus)
    }
    for (i in 1 until length) {
        result[i] = result[i] * result[i - 1]
    }
    return result
}

/**
 * `result[i] = 1 / i` for i in 1 until [length] (`result[0] = 0`); the [modulus] must be a prime >= [length].
 * O(length).
 */
fun modInverses(length: Int): ModIntArray {
    val result = IntArray(length)
    val mod = modulus
    if (length > 1) {
        result[1] = 1 % mod
    }
    for (i in 2 until length) {
        result[i] = (-ModInt(mod / i) * ModInt(result[mod % i])).value
    }
    return ModIntArray(result)
}
