package net.egork.collections.intcollection

import net.egork.generated.collections.list.IntArrayWrapper
import net.egork.generated.collections.list.IntList

object Range {
    fun range(from: Int, to: Int): IntList {
        val result = IntArray(Math.abs(from - to))
        var current = from
        if (from <= to) {
            for (i in result.indices) {
                result[i] = current++
            }
        } else {
            for (i in result.indices) {
                result[i] = current--
            }
        }
        return IntArrayWrapper(result)
    }

    fun range(n: Int): IntList {
        return range(0, n)
    }
}
