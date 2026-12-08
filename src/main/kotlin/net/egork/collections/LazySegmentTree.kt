package net.egork.collections

import net.egork.generated.collections.function.LongFilter
import net.egork.generated.collections.function.LongLongToLongFunction

/** How a pending update changes the aggregate of a node that covers [length] positions. */
fun interface LazyUpdateApplier {
    fun apply(value: Long, update: Long, length: Int): Long
}

/**
 * Lazy segment tree over `Long` values with `Long` updates, iterative (no recursion), nothing boxed.
 * Positions are 0-based, ranges are half-open `[from, to)`. Every operation is O(log n).
 *
 * - [combine] / [neutral]: associative operation on values and its neutral element;
 * - [applier]`(value, update, length)`: aggregate of a segment of `length` positions after `update`;
 * - [compose]`(old, new)`: the single update equivalent to `old` followed by `new`;
 * - [noUpdate]: an update value that means "nothing pending" (it is never passed to [applier] by pushes).
 *
 * Ready-made instances: [addSumTree], [addMinTree], [addMaxTree], [assignSumTree], [assignMinTree], [assignMaxTree].
 * Custom: `LazySegmentTree(values, 0L, 0L, { a, b -> a + b }, { v, u, len -> v + u * len }, { o, u -> o + u })`.
 */
class LazySegmentTree(
    values: LongArray,
    private val neutral: Long,
    private val noUpdate: Long,
    private val combine: LongLongToLongFunction,
    private val applier: LazyUpdateApplier,
    private val compose: LongLongToLongFunction
) {
    private val n = values.size
    private val log = if (n <= 1) 0 else 32 - Integer.numberOfLeadingZeros(n - 1)
    private val size = 1 shl log
    private val d = LongArray(2 * size)
    private val lz = LongArray(size)

    init {
        if (neutral != 0L) {
            d.fill(neutral)
        }
        if (noUpdate != 0L) {
            lz.fill(noUpdate)
        }
        System.arraycopy(values, 0, d, size, n)
        for (i in size - 1 downTo 1) {
            d[i] = combine.value(d[2 * i], d[2 * i + 1])
        }
    }

    private fun applyAll(k: Int, update: Long) {
        d[k] = applier.apply(d[k], update, size ushr (31 - Integer.numberOfLeadingZeros(k)))
        if (k < size) {
            val was = lz[k]
            lz[k] = if (was == noUpdate) update else compose.value(was, update)
        }
    }

    private fun push(k: Int) {
        val update = lz[k]
        if (update != noUpdate) {
            applyAll(2 * k, update)
            applyAll(2 * k + 1, update)
            lz[k] = noUpdate
        }
    }

    private fun pull(k: Int) {
        d[k] = combine.value(d[2 * k], d[2 * k + 1])
    }

    val length: Int get() = n

    fun get(at: Int): Long {
        val p = at + size
        for (i in log downTo 1) {
            push(p shr i)
        }
        return d[p]
    }

    fun set(at: Int, value: Long) {
        val p = at + size
        for (i in log downTo 1) {
            push(p shr i)
        }
        d[p] = value
        for (i in 1..log) {
            pull(p shr i)
        }
    }

    /** Combination of `a[from], ..., a[to - 1]` in order; [neutral] for an empty range. */
    fun query(from: Int, to: Int): Long {
        if (from >= to) {
            return neutral
        }
        var l = from + size
        var r = to + size
        for (i in log downTo 1) {
            if ((l shr i) shl i != l) {
                push(l shr i)
            }
            if ((r shr i) shl i != r) {
                push((r - 1) shr i)
            }
        }
        var left = neutral
        var right = neutral
        while (l < r) {
            if (l and 1 == 1) {
                left = combine.value(left, d[l++])
            }
            if (r and 1 == 1) {
                right = combine.value(d[--r], right)
            }
            l = l shr 1
            r = r shr 1
        }
        return combine.value(left, right)
    }

    fun queryAll(): Long = d[1]

    /** Applies [update] to the single position [at]. */
    fun update(at: Int, update: Long) {
        val p = at + size
        for (i in log downTo 1) {
            push(p shr i)
        }
        d[p] = applier.apply(d[p], update, 1)
        for (i in 1..log) {
            pull(p shr i)
        }
    }

    /** Applies [update] to every position of `[from, to)`. */
    fun update(from: Int, to: Int, update: Long) {
        if (from >= to) {
            return
        }
        var l = from + size
        var r = to + size
        for (i in log downTo 1) {
            if ((l shr i) shl i != l) {
                push(l shr i)
            }
            if ((r shr i) shl i != r) {
                push((r - 1) shr i)
            }
        }
        val l0 = l
        val r0 = r
        while (l < r) {
            if (l and 1 == 1) {
                applyAll(l++, update)
            }
            if (r and 1 == 1) {
                applyAll(--r, update)
            }
            l = l shr 1
            r = r shr 1
        }
        for (i in 1..log) {
            if ((l0 shr i) shl i != l0) {
                pull(l0 shr i)
            }
            if ((r0 shr i) shl i != r0) {
                pull((r0 - 1) shr i)
            }
        }
    }

    /**
     * Largest `r` in `[from, n]` such that `pred(query(from, r))` holds, assuming `pred` is monotone
     * (true for the empty range, never true again after becoming false). Equivalently: `r` is the first
     * position where the running combination starting at [from] stops satisfying `pred`, or `n`.
     * E.g. on a max tree the first `i >= from` with `a[i] >= x` is `maxRight(from) { it < x }`.
     */
    fun maxRight(from: Int, pred: LongFilter): Int {
        if (from >= n) {
            return n
        }
        var l = from + size
        for (i in log downTo 1) {
            push(l shr i)
        }
        var sm = neutral
        do {
            while (l and 1 == 0) {
                l = l shr 1
            }
            if (!pred.accept(combine.value(sm, d[l]))) {
                while (l < size) {
                    push(l)
                    l = l shl 1
                    val cand = combine.value(sm, d[l])
                    if (pred.accept(cand)) {
                        sm = cand
                        l++
                    }
                }
                return minOf(l - size, n)
            }
            sm = combine.value(sm, d[l])
            l++
        } while (l and -l != l)
        return n
    }

    /**
     * Smallest `l` in `[0, to]` such that `pred(query(l, to))` holds, for monotone `pred` (true for the
     * empty range). E.g. on a max tree the last `i < to` with `a[i] >= x` is `minLeft(to) { it < x } - 1`
     * (`-1` if there is none).
     */
    fun minLeft(to: Int, pred: LongFilter): Int {
        if (to <= 0) {
            return 0
        }
        var r = to + size
        for (i in log downTo 1) {
            push((r - 1) shr i)
        }
        var sm = neutral
        do {
            r--
            while (r > 1 && r and 1 == 1) {
                r = r shr 1
            }
            if (!pred.accept(combine.value(d[r], sm))) {
                while (r < size) {
                    push(r)
                    r = 2 * r + 1
                    val cand = combine.value(d[r], sm)
                    if (pred.accept(cand)) {
                        sm = cand
                        r--
                    }
                }
                return r + 1 - size
            }
            sm = combine.value(d[r], sm)
        } while (r and -r != r)
        return 0
    }
}

/** Range add, range sum. */
fun addSumTree(values: LongArray): LazySegmentTree =
    LazySegmentTree(values, 0L, 0L, { a, b -> a + b }, { v, u, len -> v + u * len }, { old, u -> old + u })

/** Range add, range sum over `n` zeros. */
fun addSumTree(n: Int): LazySegmentTree = addSumTree(LongArray(n))

/** Range add, range minimum. */
fun addMinTree(values: LongArray): LazySegmentTree =
    LazySegmentTree(values, Long.MAX_VALUE, 0L, { a, b -> if (a < b) a else b }, { v, u, _ -> v + u }, { old, u -> old + u })

/** Range add, range minimum over `n` zeros. */
fun addMinTree(n: Int): LazySegmentTree = addMinTree(LongArray(n))

/** Range add, range maximum. */
fun addMaxTree(values: LongArray): LazySegmentTree =
    LazySegmentTree(values, Long.MIN_VALUE, 0L, { a, b -> if (a > b) a else b }, { v, u, _ -> v + u }, { old, u -> old + u })

/** Range add, range maximum over `n` zeros. */
fun addMaxTree(n: Int): LazySegmentTree = addMaxTree(LongArray(n))

/** Range assign, range sum. `Long.MIN_VALUE` cannot be assigned (it marks "nothing pending"). */
fun assignSumTree(values: LongArray): LazySegmentTree =
    LazySegmentTree(values, 0L, Long.MIN_VALUE, { a, b -> a + b }, { _, u, len -> u * len }, { _, u -> u })

/** Range assign, range minimum. `Long.MIN_VALUE` cannot be assigned (it marks "nothing pending"). */
fun assignMinTree(values: LongArray): LazySegmentTree =
    LazySegmentTree(values, Long.MAX_VALUE, Long.MIN_VALUE, { a, b -> if (a < b) a else b }, { _, u, _ -> u }, { _, u -> u })

/** Range assign, range maximum. `Long.MIN_VALUE` cannot be assigned (it marks "nothing pending"). */
fun assignMaxTree(values: LongArray): LazySegmentTree =
    LazySegmentTree(values, Long.MIN_VALUE, Long.MIN_VALUE, { a, b -> if (a > b) a else b }, { _, u, _ -> u }, { _, u -> u })
