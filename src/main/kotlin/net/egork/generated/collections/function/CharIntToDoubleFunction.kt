package net.egork.generated.collections.function

fun interface CharIntToDoubleFunction {
    fun value(first: Char, second: Int): Double

    fun setSecond(second: Int): CharToDoubleFunction = CharToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Char): IntToDoubleFunction = IntToDoubleFunction { v -> value(first, v) }
}
