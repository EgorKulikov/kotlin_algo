package net.egork.generated.collections.function

fun interface DoubleIntToDoubleFunction {
    fun value(first: Double, second: Int): Double

    fun setSecond(second: Int): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Double): IntToDoubleFunction = IntToDoubleFunction { v -> value(first, v) }
}
