package net.egork.generated.collections.function

fun interface DoubleLongToIntFunction {
    fun value(first: Double, second: Long): Int

    fun setSecond(second: Long): DoubleToIntFunction = DoubleToIntFunction { v -> value(v, second) }

    fun setFirst(first: Double): LongToIntFunction = LongToIntFunction { v -> value(first, v) }
}
