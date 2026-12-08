package net.egork.generated.collections.set

import net.egork.generated.collections.IntCollection

interface IntSet : IntCollection {
    override fun count(value: Int): Int = if (contains(value)) 1 else 0
}
