package net.egork.generated.collections.function

fun interface LongCharToIntFunction {
    fun value(first: Long, second: Char): Int

    fun setSecond(second: Char): LongToIntFunction = LongToIntFunction { v -> value(v, second) }

    fun setFirst(first: Long): CharToIntFunction = CharToIntFunction { v -> value(first, v) }
}
