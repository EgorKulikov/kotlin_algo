package net.egork.generated.collections.function

fun interface LongCharToLongFunction {
    fun value(first: Long, second: Char): Long

    fun setSecond(second: Char): LongToLongFunction = LongToLongFunction { v -> value(v, second) }

    fun setFirst(first: Long): CharToLongFunction = CharToLongFunction { v -> value(first, v) }
}
