package net.egork.generated.collections.function

fun interface DoubleCharToLongFunction {
    fun value(first: Double, second: Char): Long

    fun setSecond(second: Char): DoubleToLongFunction = DoubleToLongFunction { v -> value(v, second) }

    fun setFirst(first: Double): CharToLongFunction = CharToLongFunction { v -> value(first, v) }
}
