package net.egork.generated.collections.function

fun interface LongCharToCharFunction {
    fun value(first: Long, second: Char): Char

    fun setSecond(second: Char): LongToCharFunction = LongToCharFunction { v -> value(v, second) }

    fun setFirst(first: Long): CharToCharFunction = CharToCharFunction { v -> value(first, v) }
}
