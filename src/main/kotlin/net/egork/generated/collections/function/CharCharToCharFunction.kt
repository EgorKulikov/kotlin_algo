package net.egork.generated.collections.function

fun interface CharCharToCharFunction {
    fun value(first: Char, second: Char): Char

    fun setSecond(second: Char): CharToCharFunction = CharToCharFunction { v -> value(v, second) }

    fun setFirst(first: Char): CharToCharFunction = CharToCharFunction { v -> value(first, v) }
}
