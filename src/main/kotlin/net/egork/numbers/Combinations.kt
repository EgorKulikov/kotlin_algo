package net.egork.numbers

class Combinations(length: Int, private val mod: Long) {
    private val factorial: LongArray = generateFactorial(length, mod)
    private val reverseFactorial: LongArray = generateReverseFactorials(length, mod)

    fun c(n: Int, k: Int): Long {
        if (k < 0 || k > n) {
            return 0
        }
        return factorial[n] * reverseFactorial[k] % mod * reverseFactorial[n - k] % mod
    }

    fun factorial(n: Int): Long = factorial[n]

    fun reverseFactorial(n: Int): Long = reverseFactorial[n]
}
