package net.egork.generated.collections.function

fun interface CharIntToLongFunction {
    fun value(first: Char, second: Int): Long

    fun setSecond(second: Int): CharToLongFunction = CharToLongFunction { v -> value(v, second) }

    fun setFirst(first: Char): IntToLongFunction = IntToLongFunction { v -> value(first, v) }
}
