package net.egork.misc

import net.egork.generated.collections.function.LongFilter
import net.egork.generated.collections.list.IntArrayList
import net.egork.generated.collections.list.IntList

val DX4 = intArrayOf(1, 0, -1, 0)
val DY4 = intArrayOf(0, -1, 0, 1)
val DX8 = intArrayOf(1, 1, 1, 0, -1, -1, -1, 0)
val DY8 = intArrayOf(-1, 0, 1, 1, 1, 0, -1, -1)
val DX_KNIGHT = intArrayOf(2, 1, -1, -2, -2, -1, 1, 2)
val DY_KNIGHT = intArrayOf(1, 2, 2, 1, -1, -2, -2, -1)
const val MOD9 = 1000000009
const val MOD7 = 1000000007
const val MODF = 998244353

private val ROMAN_TOKENS = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
private val ROMAN_VALUES = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)

fun josephProblem(n: Long, k: Int): Long {
    if (n == 1L) {
        return 0
    }
    if (k == 1) {
        return n - 1
    }
    if (k > n) {
        return (josephProblem(n - 1, k) + k) % n
    }
    val count = n / k
    var result = josephProblem(n - count, k)
    result -= n % k
    if (result < 0) {
        result += n
    } else {
        result += result / (k - 1)
    }
    return result
}

fun isValidCell(row: Int, column: Int, rowCount: Int, columnCount: Int): Boolean =
    row >= 0 && row < rowCount && column >= 0 && column < columnCount

fun getPath(last: IntArray, destination: Int): IntList {
    var current = destination
    val path: IntList = IntArrayList()
    while (current != -1) {
        path.add(current)
        current = last[current]
    }
    path.inPlaceReverse()
    return path
}

fun getPath(lastIndex: Array<IntArray>, lastPathNumber: Array<IntArray>, destination: Int, pathNumber: Int): IntList {
    var current = destination
    var number = pathNumber
    val path: IntList = IntArrayList()
    while (current != -1 || number != 0) {
        path.add(current)
        val nextDestination = lastIndex[current][number]
        number = lastPathNumber[current][number]
        current = nextDestination
    }
    path.inPlaceReverse()
    return path
}

fun maximalRectangleSum(array: Array<LongArray>): Long {
    val n = array.size
    val m = array[0].size
    val partialSums = Array(n + 1) { LongArray(m + 1) }
    for (i in 0 until n) {
        var rowSum = 0L
        for (j in 0 until m) {
            rowSum += array[i][j]
            partialSums[i + 1][j + 1] = partialSums[i][j + 1] + rowSum
        }
    }
    var result = Long.MIN_VALUE
    for (i in 0 until m) {
        for (j in i until m) {
            var minPartialSum = 0L
            for (k in 1..n) {
                val current = partialSums[k][j + 1] - partialSums[k][i]
                result = maxOf(result, current - minPartialSum)
                minPartialSum = minOf(minPartialSum, current)
            }
        }
    }
    return result
}

fun parseIP(ip: String): Int {
    val components = ip.split('.')
    var result = 0
    for (i in 0 until 4) {
        result += (1 shl (24 - 8 * i)) * components[i].toInt()
    }
    return result
}

fun buildIP(mask: Int): String {
    val result = StringBuilder()
    for (i in 0 until 4) {
        if (i != 0) {
            result.append('.')
        }
        result.append(mask shr (24 - 8 * i) and 255)
    }
    return result.toString()
}

fun binarySearch(from: Long, to: Long, function: LongFilter): Long {
    var left = from
    var right = to
    while (left < right) {
        val argument = left + ((right - left) shr 1)
        if (function.accept(argument)) {
            right = argument
        } else {
            left = argument + 1
        }
    }
    return left
}

fun isVowel(ch: Char): Boolean {
    val c = Character.toUpperCase(ch)
    return c == 'A' || c == 'E' || c == 'I' || c == 'O' || c == 'U' || c == 'Y'
}

fun isStrictVowel(ch: Char): Boolean {
    val c = Character.toUpperCase(ch)
    return c == 'A' || c == 'E' || c == 'I' || c == 'O' || c == 'U'
}

fun convertToRoman(number: Int): String {
    var remaining = number
    val result = StringBuilder()
    for (i in ROMAN_TOKENS.indices) {
        while (remaining >= ROMAN_VALUES[i]) {
            remaining -= ROMAN_VALUES[i]
            result.append(ROMAN_TOKENS[i])
        }
    }
    return result.toString()
}

fun convertFromRoman(number: String): Int {
    var remaining = number
    var result = 0
    for (i in ROMAN_TOKENS.indices) {
        while (remaining.startsWith(ROMAN_TOKENS[i])) {
            remaining = remaining.substring(ROMAN_TOKENS[i].length)
            result += ROMAN_VALUES[i]
        }
    }
    return result
}

fun distance(x1: Int, y1: Int, x2: Int, y2: Int): Int {
    val dx = x1 - x2
    val dy = y1 - y2
    return dx * dx + dy * dy
}

fun decreaseByOne(vararg arrays: IntArray) {
    for (array in arrays) {
        for (i in 0 until array.size) {
            array[i]--
        }
    }
}

fun getIntArray(s: String): IntArray {
    // same tokens as Java's String.split(" "): trailing empty tokens are dropped
    val tokens = if (s.isEmpty()) listOf(s) else s.split(' ').dropLastWhile { it.isEmpty() }
    val result = IntArray(tokens.size)
    for (i in 0 until result.size) {
        result[i] = tokens[i].toInt()
    }
    return result
}
