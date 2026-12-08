package net.egork.generated.collections.function

fun interface LongIntToLongFunction {
    fun value(first: Long, second: Int): Long

    fun setSecond(second: Int): LongToLongFunction = LongToLongFunction { v -> value(v, second) }

    fun setFirst(first: Long): IntToLongFunction = IntToLongFunction { v -> value(first, v) }
}
