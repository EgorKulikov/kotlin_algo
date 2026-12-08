package net.egork.generated.collections.function

fun interface CharLongToIntFunction {
    fun value(first: Char, second: Long): Int

    fun setSecond(second: Long): CharToIntFunction = CharToIntFunction { v -> value(v, second) }

    fun setFirst(first: Char): LongToIntFunction = LongToIntFunction { v -> value(first, v) }
}
