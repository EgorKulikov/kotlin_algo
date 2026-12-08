package net.egork.generated.collections.function

fun interface IntCharToLongFunction {
    fun value(first: Int, second: Char): Long

    fun setSecond(second: Char): IntToLongFunction = IntToLongFunction { v -> value(v, second) }

    fun setFirst(first: Int): CharToLongFunction = CharToLongFunction { v -> value(first, v) }
}
