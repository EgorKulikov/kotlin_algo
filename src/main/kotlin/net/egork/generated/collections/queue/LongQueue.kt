package net.egork.generated.collections.queue

import net.egork.generated.collections.LongCollection

interface LongQueue : LongCollection {
    override fun first(): Long = peek()

    fun peek(): Long

    fun poll(): Long
}
