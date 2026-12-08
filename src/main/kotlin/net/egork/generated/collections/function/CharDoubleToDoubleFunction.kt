package net.egork.generated.collections.function

fun interface CharDoubleToDoubleFunction {
    fun value(first: Char, second: Double): Double

    fun setSecond(second: Double): CharToDoubleFunction = CharToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Char): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(first, v) }
}
