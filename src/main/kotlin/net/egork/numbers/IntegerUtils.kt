package net.egork.numbers

import net.egork.generated.collections.list.IntArrayList
import net.egork.generated.collections.list.IntList
import net.egork.generated.collections.list.LongArrayList
import net.egork.generated.collections.list.LongList
import net.egork.generated.collections.pair.LongIntPair
import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.sqrt

fun gcd(a: Long, b: Long): Long {
    var x = abs(a)
    var y = abs(b)
    while (y != 0L) {
        val temp = x % y
        x = y
        y = temp
    }
    return x
}

fun gcd(a: Int, b: Int): Int {
    var x = abs(a)
    var y = abs(b)
    while (y != 0) {
        val temp = x % y
        x = y
        y = temp
    }
    return x
}

fun generatePrimes(upTo: Int): IntArray {
    val isPrime = generateBitPrimalityTable(upTo)
    val primes: IntList = IntArrayList()
    for (i in 0 until upTo) {
        if ((isPrime[i shr 5] ushr (i and 31)) and 1 == 1) {
            primes.add(i)
        }
    }
    return primes.toArray()
}

fun generatePrimalityTable(upTo: Int): BooleanArray {
    val isPrime = BooleanArray(upTo)
    if (upTo < 2) {
        return isPrime
    }
    isPrime.fill(true)
    isPrime[0] = false
    isPrime[1] = false
    var i = 2
    while (i * i < upTo) {
        if (isPrime[i]) {
            var j = i * i
            while (j < upTo) {
                isPrime[j] = false
                j += i
            }
        }
        i++
    }
    return isPrime
}

fun generateBitPrimalityTable(upTo: Int): IntArray {
    val isPrime = IntArray((upTo + 31) shr 5)
    if (upTo < 2) {
        return isPrime
    }
    isPrime.fill(-1)
    isPrime[0] = isPrime[0] and -4
    var i = 2
    while (i * i < upTo) {
        if ((isPrime[i shr 5] ushr (i and 31)) and 1 == 1) {
            var j = i * i
            while (j < upTo) {
                isPrime[j shr 5] = isPrime[j shr 5] and (-1 - (1 shl (j and 31)))
                j += i
            }
        }
        i++
    }
    return isPrime
}

fun generateDivisorTable(upTo: Int): IntArray {
    val divisor = IntArray(upTo)
    for (i in 1 until upTo) {
        divisor[i] = i
    }
    var i = 2
    while (i * i < upTo) {
        if (divisor[i] == i) {
            var j = i * i
            while (j < upTo) {
                divisor[j] = i
                j += i
            }
        }
        i++
    }
    return divisor
}

fun powerInFactorial(n: Long, p: Long): Long {
    var rem = n
    var result = 0L
    while (rem != 0L) {
        rem /= p
        result += rem
    }
    return result
}

fun sumDigits(number: CharSequence): Int {
    var result = 0
    for (i in number.length - 1 downTo 0) {
        result += digitValue(number[i])
    }
    return result
}

fun digitValue(digit: Char): Int {
    if (Character.isDigit(digit)) {
        return digit - '0'
    }
    if (Character.isUpperCase(digit)) {
        return digit.code + 10 - 'A'.code
    }
    return digit.code + 10 - 'a'.code
}

fun longCompare(a: Long, b: Long): Int {
    if (a < b) {
        return -1
    }
    if (a > b) {
        return 1
    }
    return 0
}

fun generateBinomialCoefficients(n: Int): Array<LongArray> {
    val result = Array(n + 1) { LongArray(n + 1) }
    for (i in 0..n) {
        result[i][0] = 1
        for (j in 1..i) {
            result[i][j] = result[i - 1][j - 1] + result[i - 1][j]
        }
    }
    return result
}

fun generateBinomialCoefficients(n: Int, module: Long): Array<LongArray> {
    val result = Array(n + 1) { LongArray(n + 1) }
    if (module == 1L) {
        return result
    }
    for (i in 0..n) {
        result[i][0] = 1
        for (j in 1..i) {
            result[i][j] = result[i - 1][j - 1] + result[i - 1][j]
            if (result[i][j] >= module) {
                result[i][j] -= module
            }
        }
    }
    return result
}

fun generateBinomialRow(n: Int, module: Long): LongArray {
    val result = generateReverse(n + 1, module)
    result[0] = 1
    for (i in 1..n) {
        result[i] = result[i - 1] * (n - i + 1) % module * result[i] % module
    }
    return result
}

fun representationInBase(number: Long, base: Int): IntArray {
    var rem = number
    var basePower = base.toLong()
    var exponent = 1
    while (rem >= basePower) {
        basePower *= base
        exponent++
    }
    val representation = IntArray(exponent)
    for (i in 0 until exponent) {
        basePower /= base
        representation[i] = (rem / basePower).toInt()
        rem %= basePower
    }
    return representation
}

fun trueDivide(a: Int, b: Int): Int = (a - trueMod(a, b)) / b

fun trueDivide(a: Long, b: Long): Long = (a - trueMod(a, b)) / b

fun trueMod(a: Int, b: Int): Int {
    var x = a % b
    x += b
    x %= b
    return x
}

fun trueMod(a: Long, b: Long): Long {
    var x = a % b
    x += b
    x %= b
    return x
}

fun factorial(n: Int): Long {
    var result = 1L
    for (i in 2..n) {
        result *= i
    }
    return result
}

fun factorial(n: Int, mod: Long): Long {
    var result = 1L
    for (i in 2..n) {
        result = result * i % mod
    }
    return result % mod
}

fun factorize(number: Long): MutableList<LongIntPair> {
    var rem = number
    val result = ArrayList<LongIntPair>()
    var i = 2L
    while (i * i <= rem) {
        if (rem % i == 0L) {
            var power = 0
            do {
                power++
                rem /= i
            } while (rem % i == 0L)
            result.add(LongIntPair.makePair(i, power))
        }
        i++
    }
    if (rem != 1L) {
        result.add(LongIntPair.makePair(rem, 1))
    }
    return result
}

fun getDivisors(number: Long): LongList {
    val primeDivisors = factorize(number)
    return getDivisorsImpl(primeDivisors, 0, 1, LongArrayList())
}

private fun getDivisorsImpl(primeDivisors: List<LongIntPair>, index: Int, current: Long, result: LongList): LongList {
    if (index == primeDivisors.size) {
        result.add(current)
        return result
    }
    val p = primeDivisors[index].first
    val power = primeDivisors[index].second
    var cur = current
    for (i in 0..power) {
        getDivisorsImpl(primeDivisors, index + 1, cur, result)
        cur *= p
    }
    return result
}

fun power(base: Long, exponent: Long): Long {
    if (exponent == 0L) {
        return 1
    }
    var result = power(base, exponent shr 1)
    result = result * result
    if ((exponent and 1) != 0L) {
        result = result * base
    }
    return result
}

fun power(base: Long, exponent: Long, mod: Long): Long {
    var b = base
    if (b >= mod) {
        b %= mod
    }
    if (exponent == 0L) {
        return 1 % mod
    }
    var result = power(b, exponent shr 1, mod)
    result = result * result % mod
    if ((exponent and 1) != 0L) {
        result = result * b % mod
    }
    return result
}

fun lcm(a: Long, b: Long): Long = (a / gcd(a, b)) * b

fun generateFibonacci(upTo: Long): LongArray {
    var count = 0
    var last = 0L
    var current = 1L
    while (current <= upTo) {
        val next = last + current
        last = current
        current = next
        count++
    }
    return generateFibonacci(count, -1)
}

fun generateFibonacci(count: Int, module: Long): LongArray {
    val result = LongArray(count)
    if (module == -1L) {
        if (count != 0) {
            result[0] = 1
        }
        if (count > 1) {
            result[1] = 1
        }
        for (i in 2 until count) {
            result[i] = result[i - 1] + result[i - 2]
        }
    } else {
        if (count != 0) {
            result[0] = 1 % module
        }
        if (count > 1) {
            result[1] = 1 % module
        }
        for (i in 2 until count) {
            result[i] = (result[i - 1] + result[i - 2]) % module
        }
    }
    return result
}

fun generateHappy(digits: Int): LongArray {
    val happy = LongArray((1 shl (digits + 1)) - 2)
    happy[0] = 4
    happy[1] = 7
    var first = 0
    var last = 2
    for (i in 2..digits) {
        for (j in 0 until last - first) {
            happy[last + 2 * j] = 10 * happy[first + j] + 4
            happy[last + 2 * j + 1] = 10 * happy[first + j] + 7
        }
        val next = last + 2 * (last - first)
        first = last
        last = next
    }
    return happy
}

fun generateFactorial(count: Int, module: Long): LongArray {
    val result = LongArray(count)
    if (module == -1L) {
        if (count != 0) {
            result[0] = 1
        }
        for (i in 1 until count) {
            result[i] = result[i - 1] * i
        }
    } else {
        if (count != 0) {
            result[0] = 1 % module
        }
        for (i in 1 until count) {
            result[i] = (result[i - 1] * i) % module
        }
    }
    return result
}

fun reverse(number: Long, modulo: Long): Long {
    val xy = LongArray(2)
    extGcd(number, modulo, xy)
    return trueMod(xy[0], modulo)
}

// xy receives the Bezout coefficients: a * xy[0] + b * xy[1] == gcd
private fun extGcd(a: Long, b: Long, xy: LongArray): Long {
    if (a == 0L) {
        xy[0] = 0
        xy[1] = 1
        return b
    }
    val d = extGcd(b % a, a, xy)
    val nx = xy[1] - (b / a) * xy[0]
    xy[1] = xy[0]
    xy[0] = nx
    return d
}

fun isPrime(number: Long): Boolean {
    if (number < 2) {
        return false
    }
    var i = 2L
    while (i * i <= number) {
        if (number % i == 0L) {
            return false
        }
        i++
    }
    return true
}

fun generateReverse(upTo: Int, module: Long): LongArray {
    val result = LongArray(upTo)
    if (upTo > 1) {
        result[1] = 1
    }
    for (i in 2 until upTo) {
        result[i] = (module - module / i * result[(module % i).toInt()] % module) % module
    }
    return result
}

fun generateReverseFactorials(upTo: Int, module: Long): LongArray {
    val result = generateReverse(upTo, module)
    if (upTo > 0) {
        result[0] = 1
    }
    for (i in 1 until upTo) {
        result[i] = result[i] * result[i - 1] % module
    }
    return result
}

fun generatePowers(base: Long, count: Int, mod: Long): LongArray {
    val result = LongArray(count)
    if (count != 0) {
        result[0] = 1 % mod
    }
    for (i in 1 until count) {
        result[i] = result[i - 1] * base % mod
    }
    return result
}

fun nextPrime(from: Long): Long {
    if (from <= 2) {
        return 2
    }
    var candidate = from + (1 - (from and 1))
    while (!isPrime(candidate)) {
        candidate += 2
    }
    return candidate
}

fun binomialCoefficient(n: Int, m: Int, mod: Long): Long {
    var k = m
    if (k < 0 || k > n) {
        return 0
    }
    if (2 * k > n) {
        k = n - k
    }
    var result = 1L
    for (i in n - k + 1..n) {
        result = result * i % mod
    }
    return result * BigInteger.valueOf(factorial(k, mod)).modInverse(BigInteger.valueOf(mod)).toLong() % mod
}

fun isSquare(number: Long): Boolean {
    val root = Math.round(sqrt(number.toDouble()))
    return root * root == number
}

fun findCommon(aRemainder: Long, aMod: Long, bRemainder: Long, bMod: Long): Long {
    val modGCD = gcd(aMod, bMod)
    val gcdRemainder = aRemainder % modGCD
    if (gcdRemainder != bRemainder % modGCD) {
        return -1
    }
    val am = aMod / modGCD
    val ar = aRemainder / modGCD
    val bm = bMod / modGCD
    val br = bRemainder / modGCD
    val aReverse = BigInteger.valueOf(am).modInverse(BigInteger.valueOf(bm))
    val bReverse = BigInteger.valueOf(bm).modInverse(BigInteger.valueOf(am))
    val mod = BigInteger.valueOf(am * bm)
    return bReverse.multiply(BigInteger.valueOf(ar)).mod(mod).multiply(BigInteger.valueOf(bm)).add(
        aReverse.multiply(BigInteger.valueOf(br)).mod(mod).multiply(BigInteger.valueOf(am))
    ).mod(mod).toLong() * modGCD + gcdRemainder
}

fun findCommonFast(aRemainder: Long, aMod: Long, bRemainder: Long, bMod: Long): Long {
    val aReverse = reverse(aMod, bMod)
    val bReverse = reverse(bMod, aMod)
    val mod = aMod * bMod
    return (bReverse * aRemainder % mod * bMod + aReverse * bRemainder % mod * aMod) % mod
}

fun generatePowers(base: Long, maxValue: Long): LongArray {
    if (maxValue <= 0) {
        return LongArray(0)
    }
    var size = 1
    var current = 1L
    while (maxValue / base >= current) {
        current *= base
        size++
    }
    return generatePowers(base, size, Long.MAX_VALUE)
}
