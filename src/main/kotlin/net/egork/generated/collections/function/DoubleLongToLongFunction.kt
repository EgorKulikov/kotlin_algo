package net.egork.generated.collections.function

fun interface DoubleLongToLongFunction {
    fun value(first: Double, second: Long): Long

    fun setSecond(second: Long): DoubleToLongFunction = DoubleToLongFunction { v -> value(v, second) }

    fun setFirst(first: Double): LongToLongFunction = LongToLongFunction { v -> value(first, v) }
}
