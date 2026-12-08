package net.egork.generated.collections.function

fun interface DoubleLongToDoubleFunction {
    fun value(first: Double, second: Long): Double

    fun setSecond(second: Long): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Double): LongToDoubleFunction = LongToDoubleFunction { v -> value(first, v) }
}
