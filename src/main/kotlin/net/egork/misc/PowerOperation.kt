package net.egork.misc

interface PowerOperation<V> : Operation<V> {
    fun power(base: V, exponent: Int): V
}
