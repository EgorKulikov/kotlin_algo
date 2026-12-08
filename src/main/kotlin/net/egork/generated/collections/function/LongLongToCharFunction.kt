package net.egork.generated.collections.function

fun interface LongLongToCharFunction {
    fun value(first: Long, second: Long): Char

    fun setSecond(second: Long): LongToCharFunction = LongToCharFunction { v -> value(v, second) }

    fun setFirst(first: Long): LongToCharFunction = LongToCharFunction { v -> value(first, v) }
}
