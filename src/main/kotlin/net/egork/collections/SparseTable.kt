package net.egork.collections

import net.egork.generated.collections.function.LongLongToLongFunction

/**
 * Sparse table over a static `LongArray` for an idempotent associative operation (min, max, gcd, and, or):
 * O(n log n) build and memory, O(1) query. Ranges are 0-based half-open `[from, to)` and must be non-empty.
 * See [RMQ] for the position of the minimum/maximum in O(n) memory.
 */
class SparseTable(values: LongArray, private val op: LongLongToLongFunction) {
    private val table: Array<LongArray>

    init {
        val n = values.size
        val levels = if (n == 0) 1 else 32 - Integer.numberOfLeadingZeros(n)
        table = Array(levels) { if (it == 0) values.copyOf() else LongArray(maxOf(n - (1 shl it) + 1, 0)) }
        for (k in 1 until levels) {
            val prev = table[k - 1]
            val cur = table[k]
            val half = 1 shl (k - 1)
            for (i in cur.indices) {
                cur[i] = op.value(prev[i], prev[i + half])
            }
        }
    }

    val length: Int get() = table[0].size

    fun query(from: Int, to: Int): Long {
        val k = 31 - Integer.numberOfLeadingZeros(to - from)
        val row = table[k]
        return op.value(row[from], row[to - (1 shl k)])
    }
}

/** O(1) range minimum over a static array. */
fun minSparseTable(values: LongArray): SparseTable = SparseTable(values) { a, b -> if (a < b) a else b }

/** O(1) range maximum over a static array. */
fun maxSparseTable(values: LongArray): SparseTable = SparseTable(values) { a, b -> if (a > b) a else b }
