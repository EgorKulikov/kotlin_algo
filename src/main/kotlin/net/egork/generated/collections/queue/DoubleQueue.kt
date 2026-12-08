package net.egork.generated.collections.queue

import net.egork.generated.collections.DoubleCollection

interface DoubleQueue : DoubleCollection {
    override fun first(): Double = peek()

    fun peek(): Double

    fun poll(): Double
}
