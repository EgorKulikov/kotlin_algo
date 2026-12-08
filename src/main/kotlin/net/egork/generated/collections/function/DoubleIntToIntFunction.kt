package net.egork.generated.collections.function

fun interface DoubleIntToIntFunction {
    fun value(first: Double, second: Int): Int

    fun setSecond(second: Int): DoubleToIntFunction = DoubleToIntFunction { v -> value(v, second) }

    fun setFirst(first: Double): IntToIntFunction = IntToIntFunction { v -> value(first, v) }
}
