package net.egork.generated.collections.function

fun interface CharCharToDoubleFunction {
    fun value(first: Char, second: Char): Double

    fun setSecond(second: Char): CharToDoubleFunction = CharToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Char): CharToDoubleFunction = CharToDoubleFunction { v -> value(first, v) }
}
