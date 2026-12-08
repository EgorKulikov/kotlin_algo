package net.egork.generated.collections.set

import net.egork.generated.collections.DoubleCollection

interface DoubleSet : DoubleCollection {
    override fun count(value: Double): Int = if (contains(value)) 1 else 0
}
