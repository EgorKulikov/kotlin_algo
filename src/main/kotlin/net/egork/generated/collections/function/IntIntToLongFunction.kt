package net.egork.generated.collections.function

fun interface IntIntToLongFunction {
    fun value(first: Int, second: Int): Long

    fun setSecond(second: Int): IntToLongFunction = IntToLongFunction { v -> value(v, second) }

    fun setFirst(first: Int): IntToLongFunction = IntToLongFunction { v -> value(first, v) }
}
