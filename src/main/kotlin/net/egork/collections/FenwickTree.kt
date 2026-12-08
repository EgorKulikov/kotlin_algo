package net.egork.collections

class FenwickTree(size: Int) {
    private val value = LongArray(size)

    fun get(from: Int, to: Int): Long {
        if (from > to) {
            return 0
        }
        return get(to) - get(from - 1)
    }

    private fun get(to: Int): Long {
        var at = minOf(to, value.size - 1)
        var result = 0L
        while (at >= 0) {
            result += value[at]
            at = (at and (at + 1)) - 1
        }
        return result
    }

    fun add(at: Int, value: Long) {
        var i = at
        while (i < this.value.size) {
            this.value[i] += value
            i = i or (i + 1)
        }
    }
}
