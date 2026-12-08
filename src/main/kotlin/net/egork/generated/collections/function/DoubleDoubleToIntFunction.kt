package net.egork.generated.collections.function

fun interface DoubleDoubleToIntFunction {
    fun value(first: Double, second: Double): Int

    fun setSecond(second: Double): DoubleToIntFunction = DoubleToIntFunction { v -> value(v, second) }

    fun setFirst(first: Double): DoubleToIntFunction = DoubleToIntFunction { v -> value(first, v) }
}
