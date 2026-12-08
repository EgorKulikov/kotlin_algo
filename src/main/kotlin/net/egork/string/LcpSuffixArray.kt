package net.egork.string

import net.egork.misc.sort
import java.util.Arrays

/**
 * Suffix array of a (non-cyclic) string with LCP array, built by SA-IS in O(n + alphabet) (O(n log n) when the
 * values have to be compressed first), plus O(1) longest-common-prefix queries for arbitrary suffixes.
 *
 * All positions are 0-based. [sa]`[k]` is the start of the k-th smallest suffix, [rank] is the inverse
 * permutation, [lcp]`[k]` is the common prefix length of suffixes [sa]`[k]` and [sa]`[k + 1]` (size n - 1).
 * A suffix that is a proper prefix of another one is smaller. The array passed in is kept, not copied.
 */
class LcpSuffixArray(private val str: IntArray) {
    val sa: IntArray
    val rank: IntArray
    val lcp: IntArray
    private var sparse: Array<IntArray>? = null

    constructor(s: CharSequence) : this(IntArray(s.length) { s[it].code })

    init {
        val n = str.size
        if (n == 0) {
            sa = IntArray(0)
            rank = IntArray(0)
            lcp = IntArray(0)
        } else {
            var min = str[0]
            var max = str[0]
            for (v in str) {
                if (v < min) {
                    min = v
                }
                if (v > max) {
                    max = v
                }
            }
            val shifted = IntArray(n + 1)
            val alphabet: Int
            if (max.toLong() - min <= maxOf(2L * n, 256L)) {
                for (i in 0 until n) {
                    shifted[i] = str[i] - min + 1
                }
                alphabet = max - min + 2
            } else {
                val sorted = sort(str.copyOf())
                var distinct = 1
                for (i in 1 until n) {
                    if (sorted[i] != sorted[i - 1]) {
                        sorted[distinct++] = sorted[i]
                    }
                }
                for (i in 0 until n) {
                    shifted[i] = Arrays.binarySearch(sorted, 0, distinct, str[i]) + 1
                }
                alphabet = distinct + 1
            }
            val withSentinel = sais(shifted, alphabet)
            sa = IntArray(n)
            System.arraycopy(withSentinel, 1, sa, 0, n)
            rank = IntArray(n)
            for (i in 0 until n) {
                rank[sa[i]] = i
            }
            lcp = IntArray(n - 1)
            var k = 0
            for (i in 0 until n) {
                if (k > 0) {
                    k--
                }
                if (rank[i] == n - 1) {
                    k = 0
                    continue
                }
                val j = sa[rank[i] + 1]
                while (i + k < n && j + k < n && str[i + k] == str[j + k]) {
                    k++
                }
                lcp[rank[i]] = k
            }
        }
    }

    /** Length of the string. */
    val size: Int get() = sa.size

    /**
     * Longest common prefix of the suffixes starting at positions [first] and [second] of the string.
     * O(1) after an O(n log n) time and memory sparse table built on the first call.
     */
    fun commonPrefix(first: Int, second: Int): Int {
        if (first == second) {
            return sa.size - first
        }
        var from = rank[first]
        var to = rank[second]
        if (from > to) {
            val temp = from
            from = to
            to = temp
        }
        if (from + 1 == to) {
            return lcp[from]
        }
        var table = sparse
        if (table == null) {
            val m = lcp.size
            var levels = 1
            while ((1 shl levels) <= m) {
                levels++
            }
            val created = arrayOfNulls<IntArray>(levels)
            created[0] = lcp
            for (level in 1 until levels) {
                val previous = created[level - 1]!!
                val half = 1 shl (level - 1)
                val current = IntArray(m - 2 * half + 1)
                for (i in current.indices) {
                    current[i] = minOf(previous[i], previous[i + half])
                }
                created[level] = current
            }
            @Suppress("UNCHECKED_CAST")
            table = created as Array<IntArray>
            sparse = table
        }
        val level = 31 - Integer.numberOfLeadingZeros(to - from)
        val row = table[level]
        return minOf(row[from], row[to - (1 shl level)])
    }

    /**
     * Compares substrings `[from1, to1)` and `[from2, to2)` lexicographically; negative, zero or positive.
     * Same complexity as [commonPrefix].
     */
    fun compare(from1: Int, to1: Int, from2: Int, to2: Int): Int {
        val length1 = to1 - from1
        val length2 = to2 - from2
        val common = commonPrefix(from1, from2)
        if (common >= minOf(length1, length2)) {
            return length1.compareTo(length2)
        }
        return str[from1 + common].compareTo(str[from2 + common])
    }

    // 0 if pattern is a prefix of the suffix, otherwise the sign of (suffix - pattern)
    private fun compareSuffix(start: Int, pattern: IntArray): Int {
        val n = str.size
        for (i in pattern.indices) {
            if (start + i == n) {
                return -1
            }
            val a = str[start + i]
            val b = pattern[i]
            if (a != b) {
                return if (a < b) -1 else 1
            }
        }
        return 0
    }

    /**
     * Occurrences of [pattern]: returns `[from, to)` as a two-element array such that the suffixes
     * `sa[from], ..., sa[to - 1]` are exactly those starting with [pattern]. O(|pattern| log n).
     */
    fun find(pattern: IntArray): IntArray {
        var left = 0
        var right = sa.size
        while (left < right) {
            val middle = (left + right) ushr 1
            if (compareSuffix(sa[middle], pattern) < 0) {
                left = middle + 1
            } else {
                right = middle
            }
        }
        val from = left
        right = sa.size
        while (left < right) {
            val middle = (left + right) ushr 1
            if (compareSuffix(sa[middle], pattern) <= 0) {
                left = middle + 1
            } else {
                right = middle
            }
        }
        return intArrayOf(from, left)
    }

    /** See [find]. */
    fun find(pattern: CharSequence): IntArray = find(IntArray(pattern.length) { pattern[it].code })

    companion object {
        private fun induce(
            s: IntArray, isS: BooleanArray, cnt: IntArray, sa: IntArray, bkt: IntArray, lms: IntArray, lmsCount: Int
        ) {
            val n = s.size
            Arrays.fill(sa, -1)
            var sum = 0
            for (c in cnt.indices) {
                sum += cnt[c]
                bkt[c] = sum
            }
            for (i in lmsCount - 1 downTo 0) {
                val p = lms[i]
                sa[--bkt[s[p]]] = p
            }
            sum = 0
            for (c in cnt.indices) {
                bkt[c] = sum
                sum += cnt[c]
            }
            for (i in 0 until n) {
                val j = sa[i]
                if (j > 0 && !isS[j - 1]) {
                    sa[bkt[s[j - 1]]++] = j - 1
                }
            }
            sum = 0
            for (c in cnt.indices) {
                sum += cnt[c]
                bkt[c] = sum
            }
            for (i in n - 1 downTo 0) {
                val j = sa[i]
                if (j > 0 && isS[j - 1]) {
                    sa[--bkt[s[j - 1]]] = j - 1
                }
            }
        }

        // s is nonempty, values in [0, alphabet), the last one is strictly smaller than all the others
        private fun sais(s: IntArray, alphabet: Int): IntArray {
            val n = s.size
            if (n == 1) {
                return intArrayOf(0)
            }
            val isS = BooleanArray(n)
            isS[n - 1] = true
            for (i in n - 2 downTo 0) {
                isS[i] = s[i] < s[i + 1] || (s[i] == s[i + 1] && isS[i + 1])
            }
            val cnt = IntArray(alphabet)
            for (c in s) {
                cnt[c]++
            }
            var m = 0
            for (i in 1 until n) {
                if (isS[i] && !isS[i - 1]) {
                    m++
                }
            }
            val lms = IntArray(m)
            m = 0
            for (i in 1 until n) {
                if (isS[i] && !isS[i - 1]) {
                    lms[m++] = i
                }
            }
            val sa = IntArray(n)
            val bkt = IntArray(alphabet)
            induce(s, isS, cnt, sa, bkt, lms, m)
            val sortedLms = IntArray(m)
            var at = 0
            for (p in sa) {
                if (p > 0 && isS[p] && !isS[p - 1]) {
                    sortedLms[at++] = p
                }
            }
            // end[p] is the next LMS position after the LMS position p; name[p] is the rank of its LMS substring
            val end = IntArray(n)
            for (i in 0 until m - 1) {
                end[lms[i]] = lms[i + 1]
            }
            end[lms[m - 1]] = n - 1
            val name = IntArray(n)
            var names = 1
            for (i in 1 until m) {
                val p1 = sortedLms[i - 1]
                val p2 = sortedLms[i]
                val length = end[p1] - p1
                var differ = length != end[p2] - p2
                if (!differ) {
                    for (d in 0..length) {
                        if (s[p1 + d] != s[p2 + d]) {
                            differ = true
                            break
                        }
                    }
                }
                if (differ) {
                    names++
                }
                name[p2] = names - 1
            }
            if (names < m) {
                val reduced = IntArray(m)
                for (i in 0 until m) {
                    reduced[i] = name[lms[i]]
                }
                val reducedSa = sais(reduced, names)
                for (i in 0 until m) {
                    sortedLms[i] = lms[reducedSa[i]]
                }
            }
            induce(s, isS, cnt, sa, bkt, sortedLms, m)
            return sa
        }
    }
}
