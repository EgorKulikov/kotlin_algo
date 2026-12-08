package net.egork.generated.collections.function

fun interface CharDoubleToIntFunction {
    fun value(first: Char, second: Double): Int

    fun setSecond(second: Double): CharToIntFunction = CharToIntFunction { v -> value(v, second) }

    fun setFirst(first: Char): DoubleToIntFunction = DoubleToIntFunction { v -> value(first, v) }
}
