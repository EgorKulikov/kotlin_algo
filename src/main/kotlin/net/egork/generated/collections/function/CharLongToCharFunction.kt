package net.egork.generated.collections.function

fun interface CharLongToCharFunction {
    fun value(first: Char, second: Long): Char

    fun setSecond(second: Long): CharToCharFunction = CharToCharFunction { v -> value(v, second) }

    fun setFirst(first: Char): LongToCharFunction = LongToCharFunction { v -> value(first, v) }
}
