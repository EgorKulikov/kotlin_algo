package net.egork.generated.collections.function

fun interface IntCharToCharFunction {
    fun value(first: Int, second: Char): Char

    fun setSecond(second: Char): IntToCharFunction = IntToCharFunction { v -> value(v, second) }

    fun setFirst(first: Int): CharToCharFunction = CharToCharFunction { v -> value(first, v) }
}
