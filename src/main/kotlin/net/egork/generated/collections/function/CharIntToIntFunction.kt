package net.egork.generated.collections.function

fun interface CharIntToIntFunction {
    fun value(first: Char, second: Int): Int

    fun setSecond(second: Int): CharToIntFunction = CharToIntFunction { v -> value(v, second) }

    fun setFirst(first: Char): IntToIntFunction = IntToIntFunction { v -> value(first, v) }
}
