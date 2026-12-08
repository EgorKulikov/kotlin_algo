package net.egork.numbers

import kotlin.math.sqrt

/**
 * Sum of `floor((a * i + b) / m)` for i in 0 until [n]. Requires n >= 0, m >= 1; [a] and [b] may be negative
 * (floor rounds down). `a * n + b` and the answer must fit in a Long. O(log min(a, m)).
 */
fun floorSum(n: Long, m: Long, a: Long, b: Long): Long {
    var result = 0L
    var aa = a
    var bb = b
    if (aa < 0) {
        val normalized = trueMod(aa, m)
        result -= n * (n - 1) / 2 * ((normalized - aa) / m)
        aa = normalized
    }
    if (bb < 0) {
        val normalized = trueMod(bb, m)
        result -= n * ((normalized - bb) / m)
        bb = normalized
    }
    var nn = n
    var mm = m
    while (true) {
        if (aa >= mm) {
            result += nn * (nn - 1) / 2 * (aa / mm)
            aa %= mm
        }
        if (bb >= mm) {
            result += nn * (bb / mm)
            bb %= mm
        }
        val yMax = aa * nn + bb
        if (yMax < mm) {
            break
        }
        nn = yMax / mm
        bb = yMax % mm
        val temp = mm
        mm = aa
        aa = temp
    }
    return result
}

/**
 * Extended Euclid: returns `[g, x, y]` with `a * x + b * y == g == gcd(|a|, |b|)`, and |x| <= |b|, |y| <= |a|
 * (unless these are zero). O(log min(|a|, |b|)).
 */
fun extendedGcd(a: Long, b: Long): LongArray {
    var r0 = a
    var r1 = b
    var x0 = 1L
    var x1 = 0L
    var y0 = 0L
    var y1 = 1L
    while (r1 != 0L) {
        val q = r0 / r1
        val r2 = r0 - q * r1
        r0 = r1
        r1 = r2
        val x2 = x0 - q * x1
        x0 = x1
        x1 = x2
        val y2 = y0 - q * y1
        y0 = y1
        y1 = y2
    }
    if (r0 < 0) {
        r0 = -r0
        x0 = -x0
        y0 = -y0
    }
    return longArrayOf(r0, x0, y0)
}

/** Smallest primitive root modulo the prime [p] (any Long prime; 1 for p == 2). O(p^(1/4)) expected. */
fun primitiveRoot(p: Long): Long {
    if (p == 2L) {
        return 1
    }
    val factors = primeFactors(p - 1)
    var g = 2L
    while (true) {
        var good = true
        for (i in factors.indices) {
            if (i > 0 && factors[i] == factors[i - 1]) {
                continue
            }
            if (powerMod(g, (p - 1) / factors[i], p) == 1L) {
                good = false
                break
            }
        }
        if (good) {
            return g
        }
        g++
    }
}

/**
 * Discrete logarithm: the smallest x >= 0 with `a^x == b (mod m)` (0^0 = 1), or -1 if there is none.
 * Any modulus 1 <= m < 2^31, not necessarily prime; a and b are taken modulo m (they must be non-negative).
 * Baby-step giant-step, O(sqrt(m)) time and memory.
 */
fun discreteLog(a: Long, b: Long, m: Long): Long {
    val base = a % m
    val target = b % m
    if (m == 1L || target == 1L) {
        return 0
    }
    // strip gcd(base, m) until base is invertible modulo what remains
    var mCur = m
    var bCur = target
    var scale = 1L
    var steps = 0L
    var direct = 1L
    while (true) {
        val g = gcd(base, mCur)
        if (g == 1L) {
            break
        }
        if (bCur % g != 0L) {
            return -1
        }
        mCur /= g
        bCur /= g
        scale = scale % mCur * (base / g % mCur) % mCur
        steps++
        direct = direct * base % m
        if (direct == target) {
            return steps
        }
        if (mCur == 1L) {
            return -1
        }
    }
    val am = base % mCur
    // solve scale * am^y == bCur (mod mCur), gcd(am, mCur) == 1
    val block = sqrt(mCur.toDouble()).toInt() + 1
    var capacity = 4
    while (capacity < 2 * block) {
        capacity *= 2
    }
    // open addressing: key + 1 (0 = empty) -> largest j with bCur * am^j == key
    val keys = IntArray(capacity)
    val values = IntArray(capacity)
    var cur = bCur % mCur
    for (j in 0 until block) {
        var slot = ((cur * 0x9E3779B1L) ushr 7).toInt() and (capacity - 1)
        while (keys[slot] != 0 && keys[slot] != (cur + 1).toInt()) {
            slot = (slot + 1) and (capacity - 1)
        }
        keys[slot] = (cur + 1).toInt()
        values[slot] = j
        cur = cur * am % mCur
    }
    var giant = 1L
    for (j in 0 until block) {
        giant = giant * am % mCur
    }
    var lhs = scale % mCur
    for (i in 1..block + 1) {
        lhs = lhs * giant % mCur
        var slot = ((lhs * 0x9E3779B1L) ushr 7).toInt() and (capacity - 1)
        while (keys[slot] != 0 && keys[slot] != (lhs + 1).toInt()) {
            slot = (slot + 1) and (capacity - 1)
        }
        if (keys[slot] != 0) {
            val x = i.toLong() * block - values[slot] + steps
            if (power(base, x, m) == target) {
                return x
            }
        }
    }
    return -1
}

/**
 * Square root modulo a prime [p] < 2^31: the smaller of the two x in [0, p) with `x * x == a (mod p)`, or -1 if
 * [a] is not a quadratic residue. [a] is taken modulo p (may be negative). Tonelli-Shanks, O(log^2 p).
 */
fun modSqrt(a: Long, p: Long): Long {
    val value = trueMod(a, p)
    if (value == 0L || p == 2L) {
        return value
    }
    if (power(value, (p - 1) / 2, p) != 1L) {
        return -1
    }
    val s = (p - 1).countTrailingZeroBits()
    val q = (p - 1) shr s
    var r: Long
    if (s == 1) {
        r = power(value, (p + 1) / 4, p)
    } else {
        var z = 2L
        while (power(z, (p - 1) / 2, p) != p - 1) {
            z++
        }
        var m = s
        var c = power(z, q, p)
        var t = power(value, q, p)
        r = power(value, (q + 1) / 2, p)
        while (t != 1L) {
            var i = 0
            var t2 = t
            while (t2 != 1L) {
                t2 = t2 * t2 % p
                i++
            }
            var e = c
            for (j in 0 until m - i - 1) {
                e = e * e % p
            }
            m = i
            c = e * e % p
            t = t * c % p
            r = r * e % p
        }
    }
    return minOf(r, p - r)
}
