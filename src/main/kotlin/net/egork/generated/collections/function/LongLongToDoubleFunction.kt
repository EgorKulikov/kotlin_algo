package net.egork.generated.collections.function

fun interface LongLongToDoubleFunction {
    fun value(first: Long, second: Long): Double

    fun setSecond(second: Long): LongToDoubleFunction = LongToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Long): LongToDoubleFunction = LongToDoubleFunction { v -> value(first, v) }
}
