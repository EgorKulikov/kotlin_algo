package net.egork.collections

import net.egork.generated.collections.function.LongLongToLongFunction

/**
 * Deque of `Long` values that maintains the fold of all its elements (front to back) under an associative
 * [op], which need not be commutative or invertible: two stacks with cached folds, amortised O(1) per operation.
 * `front`, `back`, `popFront`, `popBack` and `fold` require a non-empty deque.
 */
class FoldableDeque(private val op: LongLongToLongFunction) {
    // front stack: larger index is nearer the front; fold covers the element and everything behind it in the stack
    private var frontValue = LongArray(8)
    private var frontFold = LongArray(8)
    private var frontSize = 0
    // back stack: larger index is nearer the back
    private var backValue = LongArray(8)
    private var backFold = LongArray(8)
    private var backSize = 0

    val size: Int get() = frontSize + backSize

    val isEmpty: Boolean get() = frontSize + backSize == 0

    fun clear() {
        frontSize = 0
        backSize = 0
    }

    fun pushBack(value: Long) {
        if (backSize == backValue.size) {
            backValue = backValue.copyOf(2 * backSize)
            backFold = backFold.copyOf(2 * backSize)
        }
        backFold[backSize] = if (backSize == 0) value else op.value(backFold[backSize - 1], value)
        backValue[backSize++] = value
    }

    fun pushFront(value: Long) {
        if (frontSize == frontValue.size) {
            frontValue = frontValue.copyOf(2 * frontSize)
            frontFold = frontFold.copyOf(2 * frontSize)
        }
        frontFold[frontSize] = if (frontSize == 0) value else op.value(value, frontFold[frontSize - 1])
        frontValue[frontSize++] = value
    }

    // redistributes the elements so that the front stack gets the first toFront of them
    private fun rebalance(toFront: Int) {
        val total = frontSize + backSize
        val all = LongArray(total)
        for (i in 0 until frontSize) {
            all[i] = frontValue[frontSize - 1 - i]
        }
        System.arraycopy(backValue, 0, all, frontSize, backSize)
        frontSize = 0
        backSize = 0
        for (i in toFront - 1 downTo 0) {
            pushFront(all[i])
        }
        for (i in toFront until total) {
            pushBack(all[i])
        }
    }

    fun popFront(): Long {
        if (frontSize == 0) {
            rebalance((backSize + 1) shr 1)
        }
        return frontValue[--frontSize]
    }

    fun popBack(): Long {
        if (backSize == 0) {
            rebalance(frontSize shr 1)
        }
        return backValue[--backSize]
    }

    fun front(): Long = if (frontSize > 0) frontValue[frontSize - 1] else backValue[0]

    fun back(): Long = if (backSize > 0) backValue[backSize - 1] else frontValue[0]

    /** Fold of all elements from front to back. */
    fun fold(): Long {
        return if (frontSize == 0) {
            backFold[backSize - 1]
        } else if (backSize == 0) {
            frontFold[frontSize - 1]
        } else {
            op.value(frontFold[frontSize - 1], backFold[backSize - 1])
        }
    }
}
