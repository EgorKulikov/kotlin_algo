package net.egork.generated.collections.function

fun interface IntIntToDoubleFunction {
    fun value(first: Int, second: Int): Double

    fun setSecond(second: Int): IntToDoubleFunction = IntToDoubleFunction { v -> value(v, second) }

    fun setFirst(first: Int): IntToDoubleFunction = IntToDoubleFunction { v -> value(first, v) }
}
