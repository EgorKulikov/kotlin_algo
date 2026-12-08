package net.egork.generated.collections.function

fun interface CharIntToCharFunction {
    fun value(first: Char, second: Int): Char

    fun setSecond(second: Int): CharToCharFunction = CharToCharFunction { v -> value(v, second) }

    fun setFirst(first: Char): IntToCharFunction = IntToCharFunction { v -> value(first, v) }
}
