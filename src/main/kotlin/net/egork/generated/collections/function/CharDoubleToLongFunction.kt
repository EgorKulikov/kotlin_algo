package net.egork.generated.collections.function

fun interface CharDoubleToLongFunction {
    fun value(first: Char, second: Double): Long

    fun setSecond(second: Double): CharToLongFunction = CharToLongFunction { v -> value(v, second) }

    fun setFirst(first: Char): DoubleToLongFunction = DoubleToLongFunction { v -> value(first, v) }
}
