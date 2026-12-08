package net.egork.generated.collections.queue

import net.egork.generated.collections.CharCollection

interface CharQueue : CharCollection {
    override fun first(): Char = peek()

    fun peek(): Char

    fun poll(): Char
}
