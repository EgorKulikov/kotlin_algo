package net.egork.generated.collections.function

fun interface DoubleDoubleToCharFunction {
    fun value(first: Double, second: Double): Char

    fun setSecond(second: Double): DoubleToCharFunction = DoubleToCharFunction { v -> value(v, second) }

    fun setFirst(first: Double): DoubleToCharFunction = DoubleToCharFunction { v -> value(first, v) }
}
