package net.egork.generated.collections.function

fun interface IntIntToIntFunction {
    fun value(first: Int, second: Int): Int

    fun setSecond(second: Int): IntToIntFunction = IntToIntFunction { v -> value(v, second) }

    fun setFirst(first: Int): IntToIntFunction = IntToIntFunction { v -> value(first, v) }
}
