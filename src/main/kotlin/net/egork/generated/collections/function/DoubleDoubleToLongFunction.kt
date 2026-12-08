package net.egork.generated.collections.function

fun interface DoubleDoubleToLongFunction {
    fun value(first: Double, second: Double): Long

    fun setSecond(second: Double): DoubleToLongFunction = DoubleToLongFunction { v -> value(v, second) }

    fun setFirst(first: Double): DoubleToLongFunction = DoubleToLongFunction { v -> value(first, v) }
}
