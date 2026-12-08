package net.egork.generated.collections.function

fun interface CharCharToLongFunction {
    fun value(first: Char, second: Char): Long

    fun setSecond(second: Char): CharToLongFunction = CharToLongFunction { v -> value(v, second) }

    fun setFirst(first: Char): CharToLongFunction = CharToLongFunction { v -> value(first, v) }
}
