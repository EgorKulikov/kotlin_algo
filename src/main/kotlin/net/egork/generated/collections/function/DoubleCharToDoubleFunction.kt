package net.egork.generated.collections.function

fun interface DoubleCharToDoubleFunction {
    fun value(first: Double, second: Char): Double

    fun setSecond(second: Char): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Double): CharToDoubleFunction = CharToDoubleFunction { v -> value(first, v) }
}
