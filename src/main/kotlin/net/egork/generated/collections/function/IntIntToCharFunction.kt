package net.egork.generated.collections.function

fun interface IntIntToCharFunction {
    fun value(first: Int, second: Int): Char

    fun setSecond(second: Int): IntToCharFunction = IntToCharFunction { v -> value(v, second) }

    fun setFirst(first: Int): IntToCharFunction = IntToCharFunction { v -> value(first, v) }
}
