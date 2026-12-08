package net.egork.generated.collections.set

import net.egork.generated.collections.LongCollection

interface LongSet : LongCollection {
    override fun count(value: Long): Int = if (contains(value)) 1 else 0
}
