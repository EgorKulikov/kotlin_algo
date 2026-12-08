package net.egork.generated.collections.function

fun interface LongIntToDoubleFunction {
    fun value(first: Long, second: Int): Double

    fun setSecond(second: Int): LongToDoubleFunction = LongToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Long): IntToDoubleFunction = IntToDoubleFunction { v -> value(first, v) }
}
