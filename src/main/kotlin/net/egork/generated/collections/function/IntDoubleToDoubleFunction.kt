package net.egork.generated.collections.function

fun interface IntDoubleToDoubleFunction {
    fun value(first: Int, second: Double): Double

    fun setSecond(second: Double): IntToDoubleFunction = IntToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Int): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(first, v) }
}
