package net.egork.generated.collections.function

fun interface LongDoubleToDoubleFunction {
    fun value(first: Long, second: Double): Double

    fun setSecond(second: Double): LongToDoubleFunction = LongToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Long): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(first, v) }
}
