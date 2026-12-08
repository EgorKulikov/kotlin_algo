package net.egork.generated.collections.function

fun interface IntLongToDoubleFunction {
    fun value(first: Int, second: Long): Double

    fun setSecond(second: Long): IntToDoubleFunction = IntToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Int): LongToDoubleFunction = LongToDoubleFunction { v -> value(first, v) }
}
