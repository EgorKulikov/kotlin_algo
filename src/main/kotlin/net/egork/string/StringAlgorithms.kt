package net.egork.string

import java.util.Arrays

/**
 * Lyndon factorization by Duval's algorithm in O(n): the start of every factor followed by `s.size`, so factor
 * `i` is `[result[i], result[i + 1])`. Factors are Lyndon words in non-increasing order. For the empty string
 * the result is `[0]`.
 */
fun lyndonFactorization(s: IntArray): IntArray {
    val n = s.size
    val result = IntArray(n + 1)
    var size = 0
    var i = 0
    while (i < n) {
        var j = i + 1
        var k = i
        while (j < n && s[k] <= s[j]) {
            k = if (s[k] < s[j]) i else k + 1
            j++
        }
        while (i <= k) {
            result[size++] = i
            i += j - k
        }
    }
    result[size++] = n
    return result.copyOf(size)
}

/** See [lyndonFactorization]. */
fun lyndonFactorization(s: CharSequence): IntArray = lyndonFactorization(IntArray(s.length) { s[it].code })

/**
 * Start (0-based) of the lexicographically smallest cyclic shift of [s]; the smallest such start if there are
 * several. O(n), 0 for the empty string.
 */
fun minimalCyclicShift(s: IntArray): Int {
    val n = s.size
    var i = 0
    var j = 1
    var k = 0
    while (j < n && k < n) {
        var first = i + k
        if (first >= n) {
            first -= n
        }
        var second = j + k
        if (second >= n) {
            second -= n
        }
        val a = s[first]
        val b = s[second]
        if (a == b) {
            k++
        } else {
            if (a > b) {
                i += k + 1
            } else {
                j += k + 1
            }
            if (i == j) {
                j++
            }
            if (i > j) {
                val temp = i
                i = j
                j = temp
            }
            k = 0
        }
    }
    return i
}

/** See [minimalCyclicShift]. */
fun minimalCyclicShift(s: CharSequence): Int = minimalCyclicShift(IntArray(s.length) { s[it].code })

/**
 * All runs (maximal repetitions) of [s] as triples `(period, from, to)`: `s[from, to)` has minimal period
 * `period`, length at least `2 * period`, and cannot be extended in either direction. Sorted by
 * (period, from, to), without duplicates; there are fewer than n of them.
 * Lyndon-root method (Bannai et al.) with suffix arrays of the string and of its reverse, O(n log n) time and memory.
 */
fun runs(s: IntArray): Array<IntArray> {
    val n = s.size
    if (n == 0) {
        return emptyArray()
    }
    val forward = LcpSuffixArray(s)
    val backward = LcpSuffixArray(IntArray(n) { s[n - 1 - it] })
    val found = ArrayList<IntArray>()
    val stack = IntArray(n + 1)
    val lyndonEnd = IntArray(n)
    for (pass in 0 until 2) {
        val inverted = pass == 1
        var size = 0
        for (i in 0..n) {
            while (size > 0) {
                val j = stack[size - 1]
                if (i < n) {
                    val k = forward.commonPrefix(i, j)
                    if (i + k < n && ((s[j + k] < s[i + k]) != inverted)) {
                        break
                    }
                }
                lyndonEnd[j] = i
                size--
            }
            stack[size++] = i
        }
        for (i in 0 until n) {
            val j = lyndonEnd[i]
            val period = j - i
            val from = i - (if (i == 0) 0 else backward.commonPrefix(n - i, n - j))
            val to = j + (if (j >= n) 0 else forward.commonPrefix(i, j))
            if (to - from >= 2 * period) {
                found.add(intArrayOf(period, from, to))
            }
        }
    }
    val all = found.toTypedArray()
    Arrays.sort(all) { a, b ->
        if (a[0] != b[0]) {
            a[0].compareTo(b[0])
        } else if (a[1] != b[1]) {
            a[1].compareTo(b[1])
        } else {
            a[2].compareTo(b[2])
        }
    }
    var distinct = 0
    for (i in all.indices) {
        if (i == 0 || all[i][0] != all[i - 1][0] || all[i][1] != all[i - 1][1] || all[i][2] != all[i - 1][2]) {
            all[distinct++] = all[i]
        }
    }
    return all.copyOf(distinct).requireNoNulls()
}

/** See [runs]. */
fun runs(s: CharSequence): Array<IntArray> = runs(IntArray(s.length) { s[it].code })
