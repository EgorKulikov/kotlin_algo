package net.egork.generated.collections.function

fun interface LongDoubleToCharFunction {
    fun value(first: Long, second: Double): Char

    fun setSecond(second: Double): LongToCharFunction = LongToCharFunction { v -> value(v, second) }

    fun setFirst(first: Long): DoubleToCharFunction = DoubleToCharFunction { v -> value(first, v) }
}
