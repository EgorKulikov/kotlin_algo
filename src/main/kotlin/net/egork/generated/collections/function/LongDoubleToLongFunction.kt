package net.egork.generated.collections.function

fun interface LongDoubleToLongFunction {
    fun value(first: Long, second: Double): Long

    fun setSecond(second: Double): LongToLongFunction = LongToLongFunction { v -> value(v, second) }

    fun setFirst(first: Long): DoubleToLongFunction = DoubleToLongFunction { v -> value(first, v) }
}
