package net.egork.generated.collections.function

fun interface LongLongToIntFunction {
    fun value(first: Long, second: Long): Int

    fun setSecond(second: Long): LongToIntFunction = LongToIntFunction { v -> value(v, second) }

    fun setFirst(first: Long): LongToIntFunction = LongToIntFunction { v -> value(first, v) }
}
