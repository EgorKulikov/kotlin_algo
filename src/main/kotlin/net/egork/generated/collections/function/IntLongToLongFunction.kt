package net.egork.generated.collections.function

fun interface IntLongToLongFunction {
    fun value(first: Int, second: Long): Long

    fun setSecond(second: Long): IntToLongFunction = IntToLongFunction { v -> value(v, second) }

    fun setFirst(first: Int): LongToLongFunction = LongToLongFunction { v -> value(first, v) }
}
