package net.egork.numbers

/**
 * Berlekamp-Massey: the shortest `c` with `s[i] = sum over j of c[j] * s[i - 1 - j]` for all `i >= c.size`,
 * modulo the current prime [modulus]. The recurrence of a sequence of order d is found reliably from
 * its first 2d terms. O(s.size * c.size).
 */
fun berlekampMassey(s: ModIntArray): ModIntArray {
    var cur = IntArray(0)
    var prev = IntArray(0)
    var prevAt = 0
    var prevDelta = ModInt(1 % modulus)
    var hasPrev = false
    for (i in 0 until s.size) {
        var delta = s[i]
        for (j in cur.indices) {
            delta -= ModInt(cur[j]) * s[i - 1 - j]
        }
        if (delta.value == 0) {
            continue
        }
        if (!hasPrev) {
            hasPrev = true
            prev = cur
            prevAt = i
            prevDelta = delta
            cur = IntArray(i + 1)
            continue
        }
        // cur += (delta / prevDelta) * x^(i - prevAt) * (1 - prev)
        val coef = delta / prevDelta
        val shift = i - prevAt - 1
        val next = cur.copyOf(maxOf(cur.size, shift + 1 + prev.size))
        next[shift] = (ModInt(next[shift]) + coef).value
        for (j in prev.indices) {
            next[shift + 1 + j] = (ModInt(next[shift + 1 + j]) - coef * ModInt(prev[j])).value
        }
        if (i + 1 - cur.size > prevAt + 1 - prev.size) {
            prev = cur
            prevAt = i
            prevDelta = delta
        }
        cur = next
    }
    return ModIntArray(cur)
}

/**
 * [k]-th term (0-based) of the sequence that starts with [init] and continues by
 * `s[i] = sum over j of c[j] * s[i - 1 - j]`; `init.size >= c.size` is required. Bostan-Mori:
 * O(M(d) log k) for d = c.size, where M is the cost of [convolution] (quadratic for d <= 40, d log d above).
 * The modulus may be composite.
 */
fun linearRecurrenceKthTerm(init: ModIntArray, c: ModIntArray, k: Long): ModInt {
    val d = c.size
    require(init.size >= d && k >= 0)
    if (k < init.size) {
        return init[k.toInt()]
    }
    if (d == 0) {
        return ModInt(0)
    }
    // the sequence continues from the last d initial terms; the ones before need not follow the recurrence
    val skipped = init.size - d
    var rem = k - skipped
    // generating function P(x) / Q(x), Q = 1 - sum c[j] x^(j + 1), deg P < d
    var q = ModIntArray(d + 1)
    q[0] = ModInt(1 % modulus)
    for (j in 0 until d) {
        q[j + 1] = -c[j]
    }
    var p = convolution(init.copyOfRange(skipped, init.size), q).copyOf(d)
    while (rem > 0) {
        // multiplying both by Q(-x) makes the denominator even, so half of the numerator can be dropped
        val qNeg = q.copyOf()
        for (j in 1 until qNeg.size step 2) {
            qNeg[j] = -qNeg[j]
        }
        val u = convolution(p, qNeg)
        val v = convolution(q, qNeg)
        val odd = (rem and 1).toInt()
        p = ModIntArray((u.size - odd + 1) / 2) { u[2 * it + odd] }
        q = ModIntArray((v.size + 1) / 2) { v[2 * it] }
        rem = rem shr 1
    }
    return if (p.size == 0) ModInt(0) else p[0]
}

/**
 * [k]-th term (0-based) of the shortest linear recurrence consistent with [s] (prime [modulus]); [s] should hold
 * at least twice as many terms as the order of the recurrence. O(s.size^2 + M(d) log k).
 */
fun guessKthTerm(s: ModIntArray, k: Long): ModInt = linearRecurrenceKthTerm(s, berlekampMassey(s), k)
