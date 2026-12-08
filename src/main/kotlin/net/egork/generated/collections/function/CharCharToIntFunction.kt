package net.egork.generated.collections.function

fun interface CharCharToIntFunction {
    fun value(first: Char, second: Char): Int

    fun setSecond(second: Char): CharToIntFunction = CharToIntFunction { v -> value(v, second) }

    fun setFirst(first: Char): CharToIntFunction = CharToIntFunction { v -> value(first, v) }
}
