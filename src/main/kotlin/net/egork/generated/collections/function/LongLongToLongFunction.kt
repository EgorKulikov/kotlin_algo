package net.egork.generated.collections.function

fun interface LongLongToLongFunction {
    fun value(first: Long, second: Long): Long

    fun setSecond(second: Long): LongToLongFunction = LongToLongFunction { v -> value(v, second) }

    fun setFirst(first: Long): LongToLongFunction = LongToLongFunction { v -> value(first, v) }
}
