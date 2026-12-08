package net.egork.string

import java.util.Arrays

fun differs(first: String, second: String): Int {
    var result = 0
    for (i in 0 until first.length) {
        if (first[i] != second[i]) {
            result++
        }
    }
    return result
}

fun zAlgorithm(s: CharSequence): IntArray {
    val length = s.length
    val z = IntArray(length)
    var left = 0
    var right = 0
    for (i in 1 until length) {
        if (i > right) {
            var j = 0
            while (i + j < length && s[i + j] == s[j]) {
                j++
            }
            z[i] = j
            left = i
            right = i + j - 1
        } else if (z[i - left] < right - i + 1) {
            z[i] = z[i - left]
        } else {
            var j = 1
            while (right + j < length && s[right + j] == s[right - i + j]) {
                j++
            }
            z[i] = right - i + j
            left = i
            right = right + j - 1
        }
    }
    return z
}

fun prefixFunction(s: CharSequence): IntArray {
    val l = s.length
    val p = IntArray(l)
    var k = 0
    for (i in 1 until l) {
        while (k > 0 && s[k] != s[i]) {
            k = p[k - 1]
        }
        if (s[k] == s[i]) {
            k++
        }
        p[i] = k
    }
    return p
}

fun buildPrefixAutomaton(s: CharSequence): Array<IntArray> {
    return buildPrefixAutomaton(s, 'a', 'z')
}

fun buildPrefixAutomaton(s: CharSequence, from: Char, to: Char): Array<IntArray> {
    val prefixFunction = prefixFunction(s)
    val length = to - from + 1
    val result = Array(s.length + 1) { IntArray(length) }
    result[0][s[0] - from] = 1
    for (i in 1..s.length) {
        System.arraycopy(result[prefixFunction[i - 1]], 0, result[i], 0, length)
        if (i != s.length) {
            result[i][s[i] - from] = i + 1
        }
    }
    return result
}

fun suffixArray(s: CharSequence): IntArray {
    val length = s.length
    val position = IntArray(length)
    val count = IntArray(maxOf(256, length))
    val order = IntArray(length)
    for (i in 0 until length) {
        count[s[i].code]++
    }
    for (i in 1 until 256) {
        count[i] += count[i - 1]
    }
    for (i in 0 until length) {
        position[--count[s[i].code]] = i
    }
    order[position[0]] = 0
    var currentClass = 0
    for (i in 1 until length) {
        if (s[position[i]] != s[position[i - 1]]) {
            currentClass++
        }
        order[position[i]] = currentClass
    }
    val nextPosition = IntArray(length)
    val nextOrder = IntArray(length)
    var h = 0
    while ((1 shl h) < length) {
        for (i in 0 until length) {
            nextPosition[i] = position[i] - (1 shl h)
            if (nextPosition[i] < 0) {
                nextPosition[i] += length
            }
        }
        Arrays.fill(count, 0)
        for (i in 0 until length) {
            count[order[nextPosition[i]]]++
        }
        for (i in 1..currentClass) {
            count[i] += count[i - 1]
        }
        for (i in length - 1 downTo 0) {
            position[--count[order[nextPosition[i]]]] = nextPosition[i]
        }
        nextOrder[position[0]] = 0
        currentClass = 0
        for (i in 1 until length) {
            var mid1 = position[i] + (1 shl h)
            if (mid1 >= length) {
                mid1 -= length
            }
            var mid2 = position[i - 1] + (1 shl h)
            if (mid2 >= length) {
                mid2 -= length
            }
            if (order[position[i]] != order[position[i - 1]] || order[mid1] != order[mid2]) {
                currentClass++
            }
            nextOrder[position[i]] = currentClass
        }
        System.arraycopy(nextOrder, 0, order, 0, length)
        h++
    }
    return order
}

fun d1Manacher(s: String): IntArray {
    val n = s.length
    val d1 = IntArray(n)
    var l = 0
    var r = -1
    for (i in 0 until n) {
        var k = if (i > r) 0 else minOf(d1[l + r - i], r - i)
        while (i + k < n && i - k >= 0 && s[i + k] == s[i - k]) {
            ++k
        }
        d1[i] = k--
        if (i + k > r) {
            l = i - k
            r = i + k
        }
    }
    return d1
}

fun d2Manacher(s: String): IntArray {
    val n = s.length
    val d2 = IntArray(n)
    var l = 0
    var r = -1
    for (i in 0 until n) {
        var k = (if (i > r) 0 else minOf(d2[l + r - i + 1], r - i + 1)) + 1
        while (i + k - 1 < n && i - k >= 0 && s[i + k - 1] == s[i - k]) {
            ++k
        }
        d2[i] = --k
        if (i + k - 1 > r) {
            l = i - k
            r = i + k - 1
        }
    }
    return d2
}
