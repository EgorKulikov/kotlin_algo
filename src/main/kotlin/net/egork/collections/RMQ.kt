package net.egork.collections

import net.egork.generated.collections.comparator.IntComparator

/**
 * Static range-minimum by position: `position(from, to)` is the index of the leftmost smallest element of
 * the non-empty half-open range `[from, to)` in O(1), after an O(n) build with O(n) words of memory
 * (blocks of 64 with candidate masks + a sparse table over blocks).
 *
 * The order is given by [comparator] on indices `0 until n`, so any key works:
 * `RMQ(a)` - minimum of an `IntArray`/`LongArray`; [maxRMQ] - leftmost maximum;
 * `RMQ(n) { i, j -> ... }` - custom.
 */
class RMQ(private val n: Int, private val comparator: IntComparator) {
    // mask[i]: bit j is set iff position blockStart + j <= i is a candidate minimum for ranges ending at i
    private val mask = LongArray(n)
    // table[k][b]: best position over blocks b until b + 2^k
    private val table: Array<IntArray>

    constructor(values: IntArray) : this(values.size, IntComparator { i, j -> values[i].compareTo(values[j]) })

    constructor(values: LongArray) : this(values.size, IntComparator { i, j -> values[i].compareTo(values[j]) })

    init {
        val stack = IntArray(64)
        var top = 0
        for (i in 0 until n) {
            if (i and 63 == 0) {
                top = 0
                mask[i] = 1L
            } else {
                var m = mask[i - 1]
                while (top > 0 && comparator.compare(stack[top - 1], i) > 0) {
                    m = m and (1L shl (stack[top - 1] and 63)).inv()
                    top--
                }
                mask[i] = m or (1L shl (i and 63))
            }
            stack[top++] = i
        }
        val blocks = (n + 63) shr 6
        val levels = if (blocks == 0) 0 else 32 - Integer.numberOfLeadingZeros(blocks)
        table = Array(levels) { IntArray(blocks - (1 shl it) + 1) }
        if (levels > 0) {
            val first = table[0]
            for (b in 0 until blocks) {
                val end = minOf((b + 1) shl 6, n)
                first[b] = (b shl 6) + mask[end - 1].countTrailingZeroBits()
            }
            for (k in 1 until levels) {
                val prev = table[k - 1]
                val cur = table[k]
                val half = 1 shl (k - 1)
                for (b in cur.indices) {
                    cur[b] = better(prev[b], prev[b + half])
                }
            }
        }
    }

    val length: Int get() = n

    // l..r inclusive, inside one block
    private fun inBlock(l: Int, r: Int): Int {
        val m = mask[r] and (-1L shl (l and 63))
        return (r and 63.inv()) + m.countTrailingZeroBits()
    }

    // a is to the left of b
    private fun better(a: Int, b: Int): Int = if (comparator.compare(b, a) < 0) b else a

    /** Index of the leftmost smallest element of `[from, to)`; the range must be non-empty. */
    fun position(from: Int, to: Int): Int {
        val r = to - 1
        val bl = from shr 6
        val br = r shr 6
        if (bl == br) {
            return inBlock(from, r)
        }
        var best = inBlock(from, (bl shl 6) + 63)
        if (bl + 1 < br) {
            val k = 31 - Integer.numberOfLeadingZeros(br - bl - 1)
            best = better(best, better(table[k][bl + 1], table[k][br - (1 shl k)]))
        }
        return better(best, inBlock(br shl 6, r))
    }
}

/** [RMQ] whose `position` is the index of the leftmost maximum. */
fun maxRMQ(values: IntArray): RMQ = RMQ(values.size) { i, j -> values[j].compareTo(values[i]) }

/** [RMQ] whose `position` is the index of the leftmost maximum. */
fun maxRMQ(values: LongArray): RMQ = RMQ(values.size) { i, j -> values[j].compareTo(values[i]) }
