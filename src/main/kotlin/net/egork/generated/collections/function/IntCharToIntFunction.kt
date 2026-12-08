package net.egork.generated.collections.function

fun interface IntCharToIntFunction {
    fun value(first: Int, second: Char): Int

    fun setSecond(second: Char): IntToIntFunction = IntToIntFunction { v -> value(v, second) }

    fun setFirst(first: Int): CharToIntFunction = CharToIntFunction { v -> value(first, v) }
}
