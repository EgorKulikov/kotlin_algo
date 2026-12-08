package net.egork.generated.collections.function

fun interface CharLongToLongFunction {
    fun value(first: Char, second: Long): Long

    fun setSecond(second: Long): CharToLongFunction = CharToLongFunction { v -> value(v, second) }

    fun setFirst(first: Char): LongToLongFunction = LongToLongFunction { v -> value(first, v) }
}
