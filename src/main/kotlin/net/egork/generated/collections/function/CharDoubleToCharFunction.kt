package net.egork.generated.collections.function

fun interface CharDoubleToCharFunction {
    fun value(first: Char, second: Double): Char

    fun setSecond(second: Double): CharToCharFunction = CharToCharFunction { v -> value(v, second) }

    fun setFirst(first: Char): DoubleToCharFunction = DoubleToCharFunction { v -> value(first, v) }
}
