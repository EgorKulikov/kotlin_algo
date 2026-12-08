package net.egork.generated.collections.function

fun interface LongDoubleToIntFunction {
    fun value(first: Long, second: Double): Int

    fun setSecond(second: Double): LongToIntFunction = LongToIntFunction { v -> value(v, second) }

    fun setFirst(first: Long): DoubleToIntFunction = DoubleToIntFunction { v -> value(first, v) }
}
