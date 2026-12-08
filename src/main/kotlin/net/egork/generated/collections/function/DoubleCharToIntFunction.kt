package net.egork.generated.collections.function

fun interface DoubleCharToIntFunction {
    fun value(first: Double, second: Char): Int

    fun setSecond(second: Char): DoubleToIntFunction = DoubleToIntFunction { v -> value(v, second) }

    fun setFirst(first: Double): CharToIntFunction = CharToIntFunction { v -> value(first, v) }
}
