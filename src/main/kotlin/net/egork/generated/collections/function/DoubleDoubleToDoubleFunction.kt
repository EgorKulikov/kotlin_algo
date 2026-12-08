package net.egork.generated.collections.function

fun interface DoubleDoubleToDoubleFunction {
    fun value(first: Double, second: Double): Double

    fun setSecond(second: Double): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Double): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(first, v) }
}
