package net.egork.misc

import net.egork.generated.collections.comparator.IntComparator

/**
 * State maintained by [mo] for the current range of positions. Only additions on both sides and removal
 * on the left are needed (no removal on the right).
 */
interface MoWorker {
    /** Makes the state describe the empty range. */
    fun reset()

    /** Position [index] is prepended to the range. */
    fun addLeft(index: Int)

    /** Position [index] is appended to the range. */
    fun addRight(index: Int)

    /** Position [index], currently the leftmost of the range, is removed. */
    fun removeLeft(index: Int)

    /** The state now describes query number [query]; record its answer. */
    fun answer(query: Int)
}

/**
 * Mo's algorithm over positions `0 until n`: query `i` is the half-open range `[from[i], to[i])`
 * (`0 <= from[i] <= to[i] <= n`). Queries are processed ordered by (block of `from`, `to`); the worker is reset
 * at every block change and the right end only grows inside a block.
 * O((n + q) * sqrt(q)) calls of `addLeft`/`addRight`/`removeLeft`, i.e. about `n * sqrt(q)`.
 */
fun mo(n: Int, from: IntArray, to: IntArray, worker: MoWorker) {
    val q = from.size
    if (q == 0) {
        return
    }
    val block = maxOf(1, Math.ceil(n / Math.sqrt(q.toDouble())).toInt())
    val blockOf = IntArray(q) { from[it] / block }
    val order = sort(createOrder(q), IntComparator { a, b ->
        if (blockOf[a] != blockOf[b]) blockOf[a].compareTo(blockOf[b]) else to[a].compareTo(to[b])
    })
    var curBlock = -1
    var left = 0
    var right = 0
    for (i in order) {
        val l = from[i]
        val r = to[i]
        if (blockOf[i] != curBlock) {
            curBlock = blockOf[i]
            worker.reset()
            left = l
            right = l
        }
        while (right < r) {
            worker.addRight(right++)
        }
        while (left > l) {
            worker.addLeft(--left)
        }
        while (left < l) {
            worker.removeLeft(left++)
        }
        worker.answer(i)
    }
}
