package net.egork.generated.collections.queue

import net.egork.generated.collections.IntCollection

interface IntQueue : IntCollection {
    override fun first(): Int = peek()

    fun peek(): Int

    fun poll(): Int
}
