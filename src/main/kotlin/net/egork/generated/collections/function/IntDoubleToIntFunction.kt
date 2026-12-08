package net.egork.generated.collections.function

fun interface IntDoubleToIntFunction {
    fun value(first: Int, second: Double): Int

    fun setSecond(second: Double): IntToIntFunction = IntToIntFunction { v -> value(v, second) }

    fun setFirst(first: Int): DoubleToIntFunction = DoubleToIntFunction { v -> value(first, v) }
}
