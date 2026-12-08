package net.egork.generated.collections.function

fun interface IntDoubleToCharFunction {
    fun value(first: Int, second: Double): Char

    fun setSecond(second: Double): IntToCharFunction = IntToCharFunction { v -> value(v, second) }

    fun setFirst(first: Int): DoubleToCharFunction = DoubleToCharFunction { v -> value(first, v) }
}
