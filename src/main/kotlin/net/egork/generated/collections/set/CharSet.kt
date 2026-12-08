package net.egork.generated.collections.set

import net.egork.generated.collections.CharCollection

interface CharSet : CharCollection {
    override fun count(value: Char): Int = if (contains(value)) 1 else 0
}
