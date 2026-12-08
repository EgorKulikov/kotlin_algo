package net.egork.generated.collections.function

fun interface LongCharToDoubleFunction {
    fun value(first: Long, second: Char): Double

    fun setSecond(second: Char): LongToDoubleFunction = LongToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Long): CharToDoubleFunction = CharToDoubleFunction { v -> value(first, v) }
}
