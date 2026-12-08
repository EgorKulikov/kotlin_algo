package net.egork.generated.collections.function

fun interface IntDoubleToLongFunction {
    fun value(first: Int, second: Double): Long

    fun setSecond(second: Double): IntToLongFunction = IntToLongFunction { v -> value(v, second) }

    fun setFirst(first: Int): DoubleToLongFunction = DoubleToLongFunction { v -> value(first, v) }
}
