package net.egork.collections

import net.egork.generated.collections.function.LongLongToLongFunction

/**
 * Fold (by an associative [op], e.g. min, max, gcd, sum) of the last [size] pushed values, amortised O(1)
 * per `push` and O(1) per `get`, without requiring an inverse operation.
 * `get()` covers fewer values while fewer than [size] were pushed; it must not be called before the first push.
 */
class SlidingWindow(private val size: Int, private val op: LongLongToLongFunction) {
    // values of the current, incomplete block and their prefix folds
    private val window = LongArray(size)
    private val rightCum = LongArray(size)
    private var windowSize = 0
    // suffix folds of the previous complete block: leftCum[i] folds its last i + 1 values
    private val leftCum = LongArray(size)
    private var hasLeft = false

    fun push(value: Long) {
        rightCum[windowSize] = if (windowSize == 0) value else op.value(rightCum[windowSize - 1], value)
        window[windowSize++] = value
        if (windowSize == size) {
            leftCum[0] = window[size - 1]
            for (i in 1 until size) {
                leftCum[i] = op.value(window[size - 1 - i], leftCum[i - 1])
            }
            hasLeft = true
            windowSize = 0
        }
    }

    fun get(): Long {
        return if (!hasLeft) {
            rightCum[windowSize - 1]
        } else if (windowSize == 0) {
            leftCum[size - 1]
        } else {
            op.value(leftCum[size - windowSize - 1], rightCum[windowSize - 1])
        }
    }
}
