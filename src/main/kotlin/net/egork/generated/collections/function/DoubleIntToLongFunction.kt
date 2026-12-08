package net.egork.generated.collections.function

fun interface DoubleIntToLongFunction {
    fun value(first: Double, second: Int): Long

    fun setSecond(second: Int): DoubleToLongFunction = DoubleToLongFunction { v -> value(v, second) }

    fun setFirst(first: Double): IntToLongFunction = IntToLongFunction { v -> value(first, v) }
}
