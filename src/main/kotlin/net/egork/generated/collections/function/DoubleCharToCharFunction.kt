package net.egork.generated.collections.function

fun interface DoubleCharToCharFunction {
    fun value(first: Double, second: Char): Char

    fun setSecond(second: Char): DoubleToCharFunction = DoubleToCharFunction { v -> value(v, second) }

    fun setFirst(first: Double): CharToCharFunction = CharToCharFunction { v -> value(first, v) }
}
