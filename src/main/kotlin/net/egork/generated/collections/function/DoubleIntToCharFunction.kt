package net.egork.generated.collections.function

fun interface DoubleIntToCharFunction {
    fun value(first: Double, second: Int): Char

    fun setSecond(second: Int): DoubleToCharFunction = DoubleToCharFunction { v -> value(v, second) }

    fun setFirst(first: Double): IntToCharFunction = IntToCharFunction { v -> value(first, v) }
}
