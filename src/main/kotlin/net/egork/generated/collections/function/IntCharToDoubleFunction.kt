package net.egork.generated.collections.function

fun interface IntCharToDoubleFunction {
    fun value(first: Int, second: Char): Double

    fun setSecond(second: Char): IntToDoubleFunction = IntToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Int): CharToDoubleFunction = CharToDoubleFunction { v -> value(first, v) }
}
