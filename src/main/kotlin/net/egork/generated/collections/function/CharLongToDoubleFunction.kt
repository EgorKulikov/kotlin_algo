package net.egork.generated.collections.function

fun interface CharLongToDoubleFunction {
    fun value(first: Char, second: Long): Double

    fun setSecond(second: Long): CharToDoubleFunction = CharToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Char): LongToDoubleFunction = LongToDoubleFunction { v -> value(first, v) }
}
